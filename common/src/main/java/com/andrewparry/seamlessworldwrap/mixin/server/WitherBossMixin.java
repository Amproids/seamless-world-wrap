package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/** The wither flies at, faces and shoots at the nearest copy of its targets. */
@Mixin(WitherBoss.class)
public abstract class WitherBossMixin {

    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getX()D"))
    private double seamless$nearX(Entity other, Operation<Double> original) {
        return SeamWrap.nearX((Entity) (Object) this, original.call(other));
    }

    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getZ()D"))
    private double seamless$nearZ(Entity other, Operation<Double> original) {
        return SeamWrap.nearZ((Entity) (Object) this, original.call(other));
    }

    @WrapOperation(method = "performRangedAttack(ILnet/minecraft/world/entity/LivingEntity;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getX()D"))
    private double seamless$nearShotX(LivingEntity other, Operation<Double> original) {
        return SeamWrap.nearX((Entity) (Object) this, original.call(other));
    }

    @WrapOperation(method = "performRangedAttack(ILnet/minecraft/world/entity/LivingEntity;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getZ()D"))
    private double seamless$nearShotZ(LivingEntity other, Operation<Double> original) {
        return SeamWrap.nearZ((Entity) (Object) this, original.call(other));
    }
}
