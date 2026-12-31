package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.PathfinderMob;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** A mob walking to a block (turtle, cat, rabbit) knows it arrived when the block is across an edge. */
@Mixin(MoveToBlockGoal.class)
public abstract class MoveToBlockGoalMixin {

    @Shadow
    @Final
    protected PathfinderMob mob;

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;closerToCenterThan(Lnet/minecraft/core/Position;D)Z"))
    private boolean seamless$nearBlock(BlockPos block, Position from, double distance, Operation<Boolean> original) {
        return original.call(SeamWrap.near(mob, block), from, distance);
    }
}
