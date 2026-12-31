package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/** Brain mobs (villagers, piglins, wardens and more) know when they reached a target across an edge. */
@Mixin(MoveToTargetSink.class)
public abstract class MoveToTargetSinkMixin {

    @WrapOperation(method = "reachedTarget", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;distManhattan(Lnet/minecraft/core/Vec3i;)I"))
    private int seamless$nearTarget(BlockPos target, Vec3i from, Operation<Integer> original, @Local(argsOnly = true) Mob mob) {
        return original.call(SeamWrap.near(mob, target), from);
    }
}
