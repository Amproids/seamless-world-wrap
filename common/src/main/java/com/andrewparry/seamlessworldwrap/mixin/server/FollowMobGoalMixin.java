package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.ai.goal.FollowMobGoal;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Mobs that follow others (parrots) keep the right distance across an edge. */
@Mixin(FollowMobGoal.class)
public abstract class FollowMobGoalMixin {

    @Shadow
    @Final
    private Mob mob;

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;getX()D"))
    private double seamless$nearX(Mob other, Operation<Double> original) {
        return SeamWrap.nearX(mob, original.call(other));
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;getZ()D"))
    private double seamless$nearZ(Mob other, Operation<Double> original) {
        return SeamWrap.nearZ(mob, original.call(other));
    }
}
