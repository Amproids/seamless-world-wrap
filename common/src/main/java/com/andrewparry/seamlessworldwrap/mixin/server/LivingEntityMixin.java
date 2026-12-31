package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Sight lines, knockback and shields work toward the nearest copy of the other entity. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @WrapOperation(method = "hasLineOfSight", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getX()D"))
    private double seamless$nearX(Entity other, Operation<Double> original) {
        return SeamWrap.nearX((Entity) (Object) this, original.call(other));
    }

    @WrapOperation(method = "hasLineOfSight", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getZ()D"))
    private double seamless$nearZ(Entity other, Operation<Double> original) {
        return SeamWrap.nearZ((Entity) (Object) this, original.call(other));
    }

    @WrapOperation(method = {"hurt", "isDamageSourceBlocked"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/damagesource/DamageSource;getSourcePosition()Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 seamless$nearSource(DamageSource source, Operation<Vec3> original) {
        Vec3 pos = original.call(source);
        return pos == null ? null : SeamWrap.near((Entity) (Object) this, pos);
    }
}
