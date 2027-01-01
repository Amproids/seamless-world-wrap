package com.andrewparry.seamlessworldwrap;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * A world's wrap choices, chosen when the world is created and saved with it. Null means that
 * dimension doesn't wrap, except for the Nether: it wraps whenever the Overworld does, and null
 * means its size is still to be worked out from the portal scale (see {@link #withNether}). The End
 * has its own settings (by default the same as the Overworld).
 */
public record WorldWrapOptions(@Nullable WrapSettings overworld, @Nullable WrapSettings nether,
                               @Nullable WrapSettings end, boolean startInForest, int terrainOffsetX, int terrainOffsetZ) {

    /** 1 (up to 0.2.0's test builds) left out the dimensions that don't wrap. 2 always writes them, so a missing one means damage. */
    private static final int VERSION = 2;

    public static final WorldWrapOptions NONE = new WorldWrapOptions(null, null, null, false, 0, 0);

    public WorldWrapOptions(@Nullable WrapSettings overworld, @Nullable WrapSettings nether,
                            @Nullable WrapSettings end, boolean startInForest) {
        this(overworld, nether, end, startInForest, 0, 0);
    }

    public WorldWrapOptions withTerrainOffset(int x, int z) {
        return new WorldWrapOptions(overworld, nether, end, startInForest, x, z);
    }

    public WorldWrapOptions withNether(WrapSettings nether) {
        return new WorldWrapOptions(overworld, nether, end, startInForest, terrainOffsetX, terrainOffsetZ);
    }

    public static WorldWrapOptions defaults() {
        WrapSettings overworld = WrapSettings.of(true, true, 64, 64);
        return new WorldWrapOptions(overworld, null, overworld, true);
    }

    public Map<ResourceKey<Level>, WrapSettings> byDimension() {
        Map<ResourceKey<Level>, WrapSettings> map = new HashMap<>();
        if (overworld != null) {
            map.put(Level.OVERWORLD, overworld);
            map.put(Level.NETHER, nether != null ? nether : overworld.nether());
        }
        if (end != null) {
            map.put(Level.END, end);
        }
        return map;
    }

    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("version", VERSION);
        json.add("overworld", settingsToJson(overworld));
        json.add("nether", settingsToJson(nether));
        json.add("end", settingsToJson(end));
        json.addProperty("startInForest", startInForest);
        json.addProperty("terrainOffsetX", terrainOffsetX);
        json.addProperty("terrainOffsetZ", terrainOffsetZ);
        return json;
    }

    public static WorldWrapOptions fromJson(JsonObject json) {
        // Worlds made before 0.2.0 have no "nether" entry: null keeps them at the 1/8 they were made with.
        boolean mayLeaveOut = json.get("version").getAsInt() < 2;
        return new WorldWrapOptions(settingsFromJson(json.get("overworld"), mayLeaveOut), settingsFromJson(json.get("nether"), true),
                settingsFromJson(json.get("end"), mayLeaveOut),
                json.has("startInForest") && json.get("startInForest").getAsBoolean(),
                json.has("terrainOffsetX") ? json.get("terrainOffsetX").getAsInt() : 0,
                json.has("terrainOffsetZ") ? json.get("terrainOffsetZ").getAsInt() : 0);
    }

    private static JsonElement settingsToJson(@Nullable WrapSettings settings) {
        if (settings == null) {
            return JsonNull.INSTANCE;
        }
        JsonObject json = new JsonObject();
        json.addProperty("wrapEastWest", settings.wrapsX());
        json.addProperty("wrapNorthSouth", settings.wrapsZ());
        json.addProperty("widthChunks", settings.widthChunks());
        json.addProperty("lengthChunks", settings.heightChunks());
        json.addProperty("blendWidth", settings.blendWidth());
        return json;
    }

    @Nullable
    private static WrapSettings settingsFromJson(@Nullable JsonElement element, boolean mayBeMissing) {
        if (element == null && mayBeMissing) {
            return null;
        }
        if (element == null) {
            throw new IllegalArgumentException("The settings of a dimension are missing");
        }
        if (element.isJsonNull()) {
            return null;
        }
        JsonObject json = element.getAsJsonObject();
        return new WrapSettings(
                json.get("wrapEastWest").getAsBoolean(),
                json.get("wrapNorthSouth").getAsBoolean(),
                json.get("widthChunks").getAsInt(),
                json.get("lengthChunks").getAsInt(),
                json.get("blendWidth").getAsInt());
    }
}
