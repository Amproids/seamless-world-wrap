package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/** Foxes pounce the short way. */
@Mixin(targets = "net.minecraft.world.entity.animal.Fox$FoxPounceGoal")
public abstract class FoxPounceGoalMixin {

    @WrapOperation(method = "start", at = @At(value = "NEW", target = "(DDD)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 seamless$shortWay(double x, double y, double z, Operation<Vec3> original, @Local LivingEntity other) {
        return original.call(SeamWrap.shortX(other.level(), x), y, SeamWrap.shortZ(other.level(), z));
    }
}
