package com.andrewparry.seamlessworldwrap.wrap;

import com.andrewparry.seamlessworldwrap.WorldWrapState;
import com.andrewparry.seamlessworldwrap.WrapSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

/**
 * Coordinate helpers for wrapped (server-side) levels.
 *
 * <p>The server keeps one canonical copy of the world, centered on 0 along each wrapped axis. Anything outside that range is an alias of a canonical position. Lookups canonicalize;
 * positions sent to a client are moved to the alias nearest that player (see SeamPacketTranslator),
 * so each client sees an ordinary endless world.
 */
public final class SeamWrap {

    /** Wrap of the level whose chunk map (and so whose noise) is being created on this thread. */
    public static final ThreadLocal<WrapSettings> CREATING = new ThreadLocal<>();
    /** Terrain offset {x, z} for that level's noise (Start in a Forest). */
    public static final ThreadLocal<int[]> CREATING_OFFSET = new ThreadLocal<>();

    private SeamWrap() {
    }

    /** The wrap for a server level, or null if it doesn't wrap. Client levels never do: clients see an endless world. */
    @Nullable
    public static WrapSettings of(@Nullable Level level) {
        return level instanceof ServerLevel ? WorldWrapState.forDimension(level.dimension()) : null;
    }

    /** Also accepts a world-generation region, which belongs to a server level. */
    @Nullable
    public static WrapSettings of(@Nullable LevelAccessor level) {
        if (level instanceof Level l) {
            return of(l);
        }
        return level instanceof WorldGenRegion region ? of(region.getLevel()) : null;
    }

    public static BlockPos canonical(WrapSettings wrap, BlockPos pos) {
        int x = wrap.wrapX(pos.getX());
        int z = wrap.wrapZ(pos.getZ());
        return x == pos.getX() && z == pos.getZ() ? pos : new BlockPos(x, pos.getY(), z);
    }

    public static long canonicalChunk(WrapSettings wrap, long chunkPos) {
        int x = ChunkPos.getX(chunkPos);
        int z = ChunkPos.getZ(chunkPos);
        int wx = wrap.wrapChunkX(x);
        int wz = wrap.wrapChunkZ(z);
        return wx == x && wz == z ? chunkPos : ChunkPos.asLong(wx, wz);
    }

    public static ChunkPos canonicalChunk(WrapSettings wrap, ChunkPos pos) {
        int wx = wrap.wrapChunkX(pos.x);
        int wz = wrap.wrapChunkZ(pos.z);
        return wx == pos.x && wz == pos.z ? pos : new ChunkPos(wx, wz);
    }

    /** For packed block positions ({@link BlockPos#asLong}). */
    public static long canonicalBlock(WrapSettings wrap, long pos) {
        int x = BlockPos.getX(pos);
        int z = BlockPos.getZ(pos);
        int wx = wrap.wrapX(x);
        int wz = wrap.wrapZ(z);
        return wx == x && wz == z ? pos : BlockPos.asLong(wx, BlockPos.getY(pos), wz);
    }

    /** For packed section positions ({@link SectionPos#asLong}). */
    public static long canonicalSection(WrapSettings wrap, long section) {
        int x = SectionPos.x(section);
        int z = SectionPos.z(section);
        int wx = wrap.wrapChunkX(x);
        int wz = wrap.wrapChunkZ(z);
        return wx == x && wz == z ? section : SectionPos.asLong(wx, SectionPos.y(section), wz);
    }

    /** The eight one-world-size shifts {dx, dz} to neighboring copies (fewer if an axis doesn't wrap). */
    public static java.util.List<int[]> aliasShifts(WrapSettings wrap) {
        int[] xs = wrap.wrapsX() ? new int[]{0, wrap.width(), -wrap.width()} : new int[]{0};
        int[] zs = wrap.wrapsZ() ? new int[]{0, wrap.height(), -wrap.height()} : new int[]{0};
        java.util.List<int[]> out = new java.util.ArrayList<>();
        for (int dx : xs) {
            for (int dz : zs) {
                if (dx != 0 || dz != 0) {
                    out.add(new int[]{dx, dz});
                }
            }
        }
        return out;
    }

    /** Block shift (a multiple of the width) that moves x to its alias nearest {@code nearX}. */
    public static int shiftX(WrapSettings wrap, double x, double nearX) {
        return wrap.wrapsX() ? (int) Math.round((nearX - x) / wrap.width()) * wrap.width() : 0;
    }

    /** Same as {@link #shiftX} for Z. */
    public static int shiftZ(WrapSettings wrap, double z, double nearZ) {
        return wrap.wrapsZ() ? (int) Math.round((nearZ - z) / wrap.height()) * wrap.height() : 0;
    }

    /** Shortest X distance from {@code from} to {@code to}, going across the seam if that's shorter. */
    public static double deltaX(WrapSettings wrap, double from, double to) {
        return to + shiftX(wrap, to, from) - from;
    }

    public static double deltaZ(WrapSettings wrap, double from, double to) {
        return to + shiftZ(wrap, to, from) - from;
    }

    /** {@code x} moved to its copy nearest {@code self}; unchanged where the world doesn't wrap. */
    public static double nearX(Entity self, double x) {
        // No world is narrower than 16 blocks, so anything this close is already the nearest copy.
        if (Math.abs(x - self.getX()) <= 8) {
            return x;
        }
        WrapSettings wrap = of(self.level());
        return wrap == null ? x : x + shiftX(wrap, x, self.getX());
    }

    /** Same as {@link #nearX} for Z. */
    public static double nearZ(Entity self, double z) {
        if (Math.abs(z - self.getZ()) <= 8) {
            return z;
        }
        WrapSettings wrap = of(self.level());
        return wrap == null ? z : z + shiftZ(wrap, z, self.getZ());
    }

    public static Vec3 near(Entity self, Vec3 pos) {
        double x = nearX(self, pos.x);
        double z = nearZ(self, pos.z);
        return x == pos.x && z == pos.z ? pos : new Vec3(x, pos.y, z);
    }

    public static BlockPos near(Entity self, BlockPos pos) {
        int x = (int) nearX(self, pos.getX());
        int z = (int) nearZ(self, pos.getZ());
        return x == pos.getX() && z == pos.getZ() ? pos : new BlockPos(x, pos.getY(), z);
    }

    /** {@code box} moved to its copy nearest {@code self}. */
    public static AABB near(Entity self, AABB box) {
        double x = (box.minX + box.maxX) / 2;
        double z = (box.minZ + box.maxZ) / 2;
        double dx = nearX(self, x) - x;
        double dz = nearZ(self, z) - z;
        return dx == 0 && dz == 0 ? box : box.move(dx, 0, dz);
    }

    /** {@code pos} moved to its copy nearest (x, z). */
    public static Vec3 near(Level level, Vec3 pos, double x, double z) {
        WrapSettings wrap = of(level);
        return wrap == null ? pos : pos.add(shiftX(wrap, pos.x, x), 0, shiftZ(wrap, pos.z, z));
    }

    public static BlockPos near(Level level, BlockPos pos, double x, double z) {
        WrapSettings wrap = of(level);
        return wrap == null ? pos : pos.offset(shiftX(wrap, pos.getX(), x), 0, shiftZ(wrap, pos.getZ(), z));
    }

    public static double distSqr(WrapSettings wrap, BlockPos a, BlockPos b) {
        double dx = deltaX(wrap, a.getX(), b.getX());
        double dy = a.getY() - b.getY();
        double dz = deltaZ(wrap, a.getZ(), b.getZ());
        return dx * dx + dy * dy + dz * dz;
    }

    /** An X distance between two things, made the short way around. */
    public static double shortX(Level level, double dx) {
        WrapSettings wrap = of(level);
        return wrap == null ? dx : dx + shiftX(wrap, dx, 0);
    }

    /** Same as {@link #shortX} for Z. */
    public static double shortZ(Level level, double dz) {
        WrapSettings wrap = of(level);
        return wrap == null ? dz : dz + shiftZ(wrap, dz, 0);
    }

    public static Vec3 shortWay(Level level, Vec3 way) {
        return new Vec3(shortX(level, way.x), way.y, shortZ(level, way.z));
    }

    /** True if part of {@code box} lies inside the world's own range. */
    public static boolean touchesWorld(WrapSettings wrap, AABB box) {
        return (!wrap.wrapsX() || box.maxX > wrap.minX() && box.minX < wrap.minX() + wrap.width())
                && (!wrap.wrapsZ() || box.maxZ > wrap.minZ() && box.minZ < wrap.minZ() + wrap.height());
    }

    /** True if part of {@code box} lies outside the world's own range. */
    public static boolean reachesPastEdge(WrapSettings wrap, AABB box) {
        return wrap.wrapsX() && (box.minX < wrap.minX() || box.maxX > wrap.minX() + wrap.width())
                || wrap.wrapsZ() && (box.minZ < wrap.minZ() || box.maxZ > wrap.minZ() + wrap.height());
    }

    /** Runs an entity search on {@code area}, and on its copies on the other side when it reaches past an edge. */
    public static <T> List<T> searchAcross(Level level, AABB area, Function<AABB, List<T>> search) {
        List<T> here = search.apply(area);
        WrapSettings wrap = of(level);
        if (wrap == null || !reachesPastEdge(wrap, area)) {
            return here;
        }
        // A set, because in a small world the area can cover the same entity more than once.
        Set<T> found = new LinkedHashSet<>(here);
        for (int[] shift : aliasShifts(wrap)) {
            found.addAll(search.apply(area.move(shift[0], 0, shift[1])));
        }
        return new ArrayList<>(found);
    }
}
