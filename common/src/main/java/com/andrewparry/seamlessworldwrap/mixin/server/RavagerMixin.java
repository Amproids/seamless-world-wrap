package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Ravager;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/** A ravager's roar pushes away from it across an edge too. */
@Mixin(Ravager.class)
public abstract class RavagerMixin {

    @WrapOperation(method = "strongKnockback", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getX()D"))
    private double seamless$nearX(Entity other, Operation<Double> original) {
        return SeamWrap.nearX((Entity) (Object) this, original.call(other));
    }

    @WrapOperation(method = "strongKnockback", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getZ()D"))
    private double seamless$nearZ(Entity other, Operation<Double> original) {
        return SeamWrap.nearZ((Entity) (Object) this, original.call(other));
    }
}
