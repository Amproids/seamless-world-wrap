package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A stretched lead pulls toward the nearest copy of whoever holds it. */
@Mixin(Leashable.class)
public interface LeashableMixin {

    // Also sees the led mob's own position, which is always its own nearest copy.
    @WrapOperation(method = "legacyElasticRangeLeashBehaviour", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getX()D"))
    private static double seamless$nearX(Entity other, Operation<Double> original, Entity leashed, Entity holder, float distance) {
        return SeamWrap.nearX(leashed, original.call(other));
    }

    @WrapOperation(method = "legacyElasticRangeLeashBehaviour", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getZ()D"))
    private static double seamless$nearZ(Entity other, Operation<Double> original, Entity leashed, Entity holder, float distance) {
        return SeamWrap.nearZ(leashed, original.call(other));
    }
}
