package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/** Shulker bullets home in on the nearest copy of their target. */
@Mixin(ShulkerBullet.class)
public abstract class ShulkerBulletMixin {

    @WrapOperation(method = "selectNextMoveDirection", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getX()D"))
    private double seamless$nearX(Entity other, Operation<Double> original) {
        return SeamWrap.nearX((Entity) (Object) this, original.call(other));
    }

    @WrapOperation(method = "selectNextMoveDirection", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getZ()D"))
    private double seamless$nearZ(Entity other, Operation<Double> original) {
        return SeamWrap.nearZ((Entity) (Object) this, original.call(other));
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;blockPosition()Lnet/minecraft/core/BlockPos;"))
    private BlockPos seamless$nearBlock(Entity target, Operation<BlockPos> original) {
        return SeamWrap.near((Entity) (Object) this, original.call(target));
    }
}
