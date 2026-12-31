package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** "Can I walk to it" compares the end of the path with the nearest copy of the target. */
@Mixin(TargetGoal.class)
public abstract class TargetGoalMixin {

    @Shadow
    @Final
    protected Mob mob;

    @WrapOperation(method = "canReach", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getBlockX()I"))
    private int seamless$nearX(LivingEntity target, Operation<Integer> original) {
        return (int) SeamWrap.nearX(mob, original.call(target));
    }

    @WrapOperation(method = "canReach", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getBlockZ()I"))
    private int seamless$nearZ(LivingEntity target, Operation<Integer> original) {
        return (int) SeamWrap.nearZ(mob, original.call(target));
    }
}
