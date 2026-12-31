package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.andrewparry.seamlessworldwrap.WrapSettings;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.Comparator;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.stream.Stream;

/** Searches for points of interest (portals, beds, job sites, bells, hives, lightning rods) go across an edge.
 * They are stored at canonical positions only, so a search also has to look there. */
@Mixin(PoiManager.class)
public abstract class PoiManagerMixin {

    @Shadow
    public abstract Stream<PoiRecord> getInChunk(Predicate<Holder<PoiType>> type, ChunkPos chunk, PoiManager.Occupancy status);

    @Shadow
    public abstract Stream<PoiRecord> getInSquare(Predicate<Holder<PoiType>> type, BlockPos pos, int distance, PoiManager.Occupancy status);

    @Unique
    private WrapSettings seamless$wrap() {
        return ((SectionStorageAccessor) this).seamless$level() instanceof ServerLevel level ? SeamWrap.of(level) : null;
    }

    @Inject(method = "getInSquare", at = @At("HEAD"), cancellable = true)
    private void seamless$squareAcross(Predicate<Holder<PoiType>> type, BlockPos pos, int distance, PoiManager.Occupancy status,
                                       CallbackInfoReturnable<Stream<PoiRecord>> cir) {
        WrapSettings wrap = seamless$wrap();
        if (wrap == null) {
            return;
        }
        cir.setReturnValue(ChunkPos.rangeClosed(new ChunkPos(pos), Math.floorDiv(distance, 16) + 1)
                .map(chunk -> SeamWrap.canonicalChunk(wrap, chunk))
                .distinct() // in a small world the square can cover a chunk more than once
                .flatMap(chunk -> getInChunk(type, chunk, status))
                .filter(poi -> Math.abs(SeamWrap.deltaX(wrap, pos.getX(), poi.getPos().getX())) <= distance
                        && Math.abs(SeamWrap.deltaZ(wrap, pos.getZ(), poi.getPos().getZ())) <= distance));
    }

    @Inject(method = "getInRange", at = @At("HEAD"), cancellable = true)
    private void seamless$rangeAcross(Predicate<Holder<PoiType>> type, BlockPos pos, int distance, PoiManager.Occupancy status,
                                      CallbackInfoReturnable<Stream<PoiRecord>> cir) {
        WrapSettings wrap = seamless$wrap();
        if (wrap != null) {
            cir.setReturnValue(getInSquare(type, pos, distance, status)
                    .filter(poi -> SeamWrap.distSqr(wrap, poi.getPos(), pos) <= (double) (distance * distance)));
        }
    }

    /** "Closest first" uses the same distances. */
    @WrapOperation(method = {
            "findAllClosestFirstWithType",
            "findClosestWithType",
            "findClosest(Ljava/util/function/Predicate;Lnet/minecraft/core/BlockPos;ILnet/minecraft/world/entity/ai/village/poi/PoiManager$Occupancy;)Ljava/util/Optional;",
            "findClosest(Ljava/util/function/Predicate;Ljava/util/function/Predicate;Lnet/minecraft/core/BlockPos;ILnet/minecraft/world/entity/ai/village/poi/PoiManager$Occupancy;)Ljava/util/Optional;"},
            at = @At(value = "INVOKE", target = "Ljava/util/Comparator;comparingDouble(Ljava/util/function/ToDoubleFunction;)Ljava/util/Comparator;"))
    private Comparator<Object> seamless$closestAcross(ToDoubleFunction<Object> distance, Operation<Comparator<Object>> original,
                                                      @Local(argsOnly = true) BlockPos pos) {
        WrapSettings wrap = seamless$wrap();
        return wrap == null ? original.call(distance)
                : Comparator.comparingDouble(found -> SeamWrap.distSqr(wrap, seamless$posOf(found), pos));
    }

    @Unique
    private static BlockPos seamless$posOf(Object found) {
        if (found instanceof PoiRecord poi) {
            return poi.getPos();
        }
        return (BlockPos) (found instanceof Pair<?, ?> pair ? pair.getSecond() : found);
    }

    @ModifyExpressionValue(method = "ensureLoadedAndValid", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/core/SectionPos;aroundChunk(Lnet/minecraft/world/level/ChunkPos;III)Ljava/util/stream/Stream;"))
    private Stream<SectionPos> seamless$loadCanonical(Stream<SectionPos> sections) {
        WrapSettings wrap = seamless$wrap();
        return wrap == null ? sections : sections
                .map(section -> SectionPos.of(SeamWrap.canonicalChunk(wrap, section.chunk()), section.y())).distinct();
    }

    @ModifyVariable(method = {"add", "remove", "release", "exists", "getType"}, at = @At("HEAD"), argsOnly = true)
    private BlockPos seamless$canonicalPos(BlockPos pos) {
        WrapSettings wrap = seamless$wrap();
        return wrap == null ? pos : SeamWrap.canonical(wrap, pos);
    }
}
