package com.andrewparry.seamlessworldwrap;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.Reader;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Map;

/**
 * The running server's wrap settings, per dimension. Loaded from the world folder before any level
 * is created; a new world takes the choices from the Create World screen (or, on a dedicated
 * server, the config file); a world made before the mod was added never wraps.
 */
public final class WorldWrapState {

    public static final String FILE_NAME = SeamlessWorldWrap.MOD_ID + ".json";
    /** A second copy, in the game's own data folder. Without it, a wrapped world that lost its settings looks like one from before the mod. */
    public static final String COPY_NAME = "data/" + FILE_NAME;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().serializeNulls().create();

    private static volatile Map<ResourceKey<Level>, WrapSettings> active = Map.of();
    private static volatile WorldWrapOptions options = WorldWrapOptions.NONE;
    /** Set by the Create World screen when a world is created; consumed by that world's server. */
    @Nullable
    private static volatile WorldWrapOptions pendingNewWorld;

    private WorldWrapState() {
    }

    @Nullable
    public static WrapSettings forDimension(ResourceKey<Level> dimension) {
        return active.get(dimension);
    }

    /** True while the running server has any wrapped dimension. */
    public static boolean anyWrap() {
        return !active.isEmpty();
    }

    public static WorldWrapOptions options() {
        return options;
    }

    public static void setPendingNewWorld(@Nullable WorldWrapOptions pending) {
        pendingNewWorld = pending;
    }

    /**
     * @param worldDir  the world's folder
     * @param brandNew  true if the world has no saved data yet
     */
    /** Works out anything a brand-new world needs from its seed and dimensions (Start in a Forest, Nether size). */
    @FunctionalInterface
    public interface NewWorldSetup {
        WorldWrapOptions finish(WorldWrapOptions chosen);
    }

    /** Terrain offset for a dimension's noise (only the Overworld moves, for Start in a Forest). */
    public static int[] terrainOffset(ResourceKey<Level> dimension) {
        WorldWrapOptions o = options;
        return dimension == Level.OVERWORLD ? new int[]{o.terrainOffsetX(), o.terrainOffsetZ()} : new int[]{0, 0};
    }

    public static void load(Path worldDir, boolean brandNew) {
        load(worldDir, brandNew, chosen -> chosen);
    }

    public static void load(Path worldDir, boolean brandNew, NewWorldSetup setup) {
        WorldWrapOptions loaded = findSaved(worldDir, brandNew || pendingNewWorld != null);
        if (loaded == null) {
            WorldWrapOptions pending = pendingNewWorld;
            if (pending != null) {
                loaded = pending;
            } else if (brandNew) {
                loaded = WrapConfig.loadDefaults(SeamlessWorldWrap.configFile());
            } else {
                loaded = WorldWrapOptions.NONE; // existing world from before the mod: leave it alone
            }
            if (loaded.overworld() != null) {
                loaded = setup.finish(loaded);
            }
        }
        save(worldDir, loaded);
        pendingNewWorld = null;
        options = loaded;
        active = Map.copyOf(loaded.byDimension());
        SeamlessWorldWrap.LOG.info("World wrap for this world: {}", active.isEmpty() ? "off" : active);
    }

    public static void clear() {
        active = Map.of();
        options = WorldWrapOptions.NONE;
    }

    /** True if this world's settings can't be used, so opening the world would fail. */
    public static boolean isDamaged(Path worldDir) {
        try {
            findSaved(worldDir, false);
            return false;
        } catch (IllegalStateException e) {
            SeamlessWorldWrap.LOG.error(e.getMessage(), e.getCause());
            return true;
        }
    }

    /**
     * The settings saved with a world, from whichever copy is whole. Null means it has none: a world
     * from before the mod. A new world can't have a copy of its own yet, so it only looks at the file.
     *
     * @throws IllegalStateException if the world has settings, but no whole copy of them
     */
    @Nullable
    public static WorldWrapOptions findSaved(Path worldDir, boolean newWorld) {
        Path file = worldDir.resolve(FILE_NAME);
        Path copy = worldDir.resolve(COPY_NAME);
        boolean hasCopy = !newWorld && Files.exists(copy);
        if (!Files.exists(file) && !hasCopy) {
            return null;
        }
        try {
            return read(file);
        } catch (IllegalStateException damaged) {
            if (!hasCopy) {
                throw damaged;
            }
            WorldWrapOptions fromCopy;
            try {
                fromCopy = read(copy);
            } catch (IllegalStateException copyDamaged) {
                damaged.addSuppressed(copyDamaged);
                throw damaged;
            }
            SeamlessWorldWrap.LOG.warn("{} is missing or damaged, using the copy in {}", file, copy);
            return fromCopy;
        }
    }

    /** Saves both copies, or only the one that's missing, damaged or different. */
    public static void save(Path worldDir, WorldWrapOptions value) {
        for (String name : new String[]{FILE_NAME, COPY_NAME}) {
            Path file = worldDir.resolve(name);
            if (!holds(file, value)) {
                write(file, value);
            }
        }
    }

    private static boolean holds(Path file, WorldWrapOptions value) {
        try {
            return Files.exists(file) && read(file).equals(value);
        } catch (IllegalStateException e) {
            return false;
        }
    }

    /**
     * Never falls back to "off": a wrapped world opened without its settings would get new land past
     * its edges and lose what connects them.
     *
     * @throws IllegalStateException if the file can't be read or isn't whole
     */
    public static WorldWrapOptions read(Path file) {
        try (Reader reader = Files.newBufferedReader(file)) {
            return WorldWrapOptions.fromJson(GSON.fromJson(reader, JsonElement.class).getAsJsonObject());
        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException("This world's wrap settings are damaged, so it wasn't opened: without them the world "
                    + "would be damaged too. Nothing was changed. Restore this file from a backup: " + file.toAbsolutePath(), e);
        }
    }

    /**
     * Writes a new file and then swaps it in, so a crash halfway leaves the old file or none, never half of one.
     *
     * @throws IllegalStateException if it can't be saved
     */
    public static void write(Path file, WorldWrapOptions value) {
        Path unfinished = file.resolveSibling(FILE_NAME + ".tmp");
        try {
            Files.createDirectories(file.getParent());
            try (FileChannel channel = FileChannel.open(unfinished, StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {
                ByteBuffer bytes = StandardCharsets.UTF_8.encode(GSON.toJson(value.toJson()));
                while (bytes.hasRemaining()) {
                    channel.write(bytes);
                }
                channel.force(true);
            }
            try {
                Files.move(unfinished, file, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(unfinished, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Couldn't save this world's wrap settings, so it wasn't opened: " + file.toAbsolutePath(), e);
        }
    }
}
