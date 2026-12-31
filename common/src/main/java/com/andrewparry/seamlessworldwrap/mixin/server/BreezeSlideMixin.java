package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.monster.breeze.Slide;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/** Breezes slide toward the nearest copy of their target. */
@Mixin(Slide.class)
public abstract class BreezeSlideMixin {

    @WrapOperation(method = "randomPointInMiddleCircle", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;position()Lnet/minecraft/world/phys/Vec3;"))
    private static Vec3 seamless$nearTarget(LivingEntity target, Operation<Vec3> original, @Local(argsOnly = true) Breeze breeze) {
        return SeamWrap.near(breeze, original.call(target));
    }
}
