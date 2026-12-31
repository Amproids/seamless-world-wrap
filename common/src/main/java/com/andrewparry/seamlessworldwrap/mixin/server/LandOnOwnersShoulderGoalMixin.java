package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.ai.goal.LandOnOwnersShoulderGoal;
import net.minecraft.world.entity.animal.ShoulderRidingEntity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Parrots can land on the nearest copy of their owner. */
@Mixin(LandOnOwnersShoulderGoal.class)
public abstract class LandOnOwnersShoulderGoalMixin {

    @Shadow
    @Final
    private ShoulderRidingEntity entity;

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;intersects(Lnet/minecraft/world/phys/AABB;)Z"))
    private boolean seamless$nearOwner(AABB box, AABB owner, Operation<Boolean> original) {
        return original.call(box, SeamWrap.near(entity, owner));
    }
}
