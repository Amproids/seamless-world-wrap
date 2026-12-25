package com.andrewparry.seamlessworldwrap.worldgen;

import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import com.andrewparry.seamlessworldwrap.WrapSettings;
import org.jetbrains.annotations.Nullable;

/**
 * How far apart portals come out. On Auto, the Nether's size follows the game's portal scale
 * (vanilla: one Nether block counts as 8 Overworld blocks). With a custom size it's the other way
 * around: the portal scale follows the two sizes, so every spot has one matching spot.
 */
public final class PortalScale {

    private static final double VANILLA = 8;

    private PortalScale() {
    }

    /**
     * Asks the game the same way its portals do, so data packs that replace the Nether's dimension
     * type and mods that change what it answers are both covered without knowing about either.
     */
    public static double find(RegistryAccess registries) {
        Registry<LevelStem> stems = registries.registryOrThrow(Registries.LEVEL_STEM);
        LevelStem overworld = stems.get(LevelStem.OVERWORLD);
        LevelStem nether = stems.get(LevelStem.NETHER);
        if (overworld == null || nether == null) {
            return VANILLA;
        }
        return DimensionType.getTeleportationScale(nether.type().value(), overworld.type().value());
    }

    /** What to multiply X by when going {@code from} one dimension {@code to} another; the game's own scale if X doesn't wrap. */
    public static double acrossX(@Nullable WrapSettings from, @Nullable WrapSettings to, double gameScale) {
        return from != null && to != null && from.wrapsX() && to.wrapsX() ? (double) to.width() / from.width() : gameScale;
    }

    /** Same as {@link #acrossX} for Z. */
    public static double acrossZ(@Nullable WrapSettings from, @Nullable WrapSettings to, double gameScale) {
        return from != null && to != null && from.wrapsZ() && to.wrapsZ() ? (double) to.height() / from.height() : gameScale;
    }
}
