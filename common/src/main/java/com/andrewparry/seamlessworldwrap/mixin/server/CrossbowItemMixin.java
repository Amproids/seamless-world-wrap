package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/** Pillagers and piglins shoot at the nearest copy of their target. */
@Mixin(CrossbowItem.class)
public abstract class CrossbowItemMixin {

    @WrapOperation(method = "shootProjectile", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getX()D"))
    private double seamless$nearX(LivingEntity other, Operation<Double> original, @Local(argsOnly = true, ordinal = 0) LivingEntity shooter) {
        return SeamWrap.nearX(shooter, original.call(other));
    }

    @WrapOperation(method = "shootProjectile", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getZ()D"))
    private double seamless$nearZ(LivingEntity other, Operation<Double> original, @Local(argsOnly = true, ordinal = 0) LivingEntity shooter) {
        return SeamWrap.nearZ(shooter, original.call(other));
    }
}
