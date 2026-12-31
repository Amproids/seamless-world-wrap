package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.andrewparry.seamlessworldwrap.WrapSettings;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Explosions hurt and push entities across an edge. */
@Mixin(Explosion.class)
public abstract class ExplosionMixin {

    @Shadow
    @Final
    private Level level;

    @Shadow
    @Final
    private double x;

    @Shadow
    @Final
    private double z;

    @WrapOperation(method = "explode", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getX()D"))
    private double seamless$nearX(Entity entity, Operation<Double> original) {
        double entityX = original.call(entity);
        WrapSettings wrap = SeamWrap.of(level);
        return wrap == null ? entityX : entityX + SeamWrap.shiftX(wrap, entityX, x);
    }

    @WrapOperation(method = "explode", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getZ()D"))
    private double seamless$nearZ(Entity entity, Operation<Double> original) {
        double entityZ = original.call(entity);
        WrapSettings wrap = SeamWrap.of(level);
        return wrap == null ? entityZ : entityZ + SeamWrap.shiftZ(wrap, entityZ, z);
    }

    @ModifyVariable(method = "getSeenPercent", at = @At("HEAD"), argsOnly = true)
    private static Vec3 seamless$nearBlast(Vec3 center, Vec3 sameCenter, Entity entity) {
        return SeamWrap.near(entity, center);
    }
}
