package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Spiders, wolves and cats leap toward the nearest copy of their target. */
@Mixin(LeapAtTargetGoal.class)
public abstract class LeapAtTargetGoalMixin {

    @Shadow
    @Final
    private Mob mob;

    @WrapOperation(method = "start", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getX()D"))
    private double seamless$nearX(LivingEntity other, Operation<Double> original) {
        return SeamWrap.nearX(mob, original.call(other));
    }

    @WrapOperation(method = "start", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getZ()D"))
    private double seamless$nearZ(LivingEntity other, Operation<Double> original) {
        return SeamWrap.nearZ(mob, original.call(other));
    }
}
