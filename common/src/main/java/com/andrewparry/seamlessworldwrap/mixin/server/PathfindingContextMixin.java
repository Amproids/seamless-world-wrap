package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.WrapSettings;
import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathTypeCache;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The game remembers what each block means for walking and forgets it when that block changes, by its
 * real position. Positions past an edge would never be forgotten, so those are worked out every time.
 */
@Mixin(PathfindingContext.class)
public abstract class PathfindingContextMixin {

    @Unique
    private WrapSettings seamless$wrap;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void seamless$initWrap(CollisionGetter level, Mob mob, CallbackInfo ci) {
        seamless$wrap = SeamWrap.of(mob.level());
    }

    @WrapOperation(method = "getPathTypeFromState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/pathfinder/PathTypeCache;getOrCompute(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/pathfinder/PathType;"))
    private PathType seamless$noCachePastEdges(PathTypeCache cache, BlockGetter level, BlockPos pos, Operation<PathType> original) {
        if (seamless$wrap != null && (seamless$wrap.wrapX(pos.getX()) != pos.getX() || seamless$wrap.wrapZ(pos.getZ()) != pos.getZ())) {
            cache.invalidate(pos);
        }
        return original.call(cache, level, pos);
    }
}
