package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/** Foxes check the way to the nearest copy of their prey. */
@Mixin(Fox.class)
public abstract class FoxMixin {

    @WrapOperation(method = "isPathClear", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getX()D"))
    private static double seamless$nearX(LivingEntity other, Operation<Double> original, @Local(argsOnly = true) Fox fox) {
        return SeamWrap.nearX(fox, original.call(other));
    }

    @WrapOperation(method = "isPathClear", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getZ()D"))
    private static double seamless$nearZ(LivingEntity other, Operation<Double> original, @Local(argsOnly = true) Fox fox) {
        return SeamWrap.nearZ(fox, original.call(other));
    }
}
