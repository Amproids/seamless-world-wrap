package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Melee reach, facing and home range use the nearest copy. */
@Mixin(Mob.class)
public abstract class MobMixin {

    @WrapOperation(method = "lookAt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getX()D"))
    private double seamless$nearX(Entity other, Operation<Double> original) {
        return SeamWrap.nearX((Entity) (Object) this, original.call(other));
    }

    @WrapOperation(method = "lookAt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getZ()D"))
    private double seamless$nearZ(Entity other, Operation<Double> original) {
        return SeamWrap.nearZ((Entity) (Object) this, original.call(other));
    }

    @WrapOperation(method = "isWithinMeleeAttackRange", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;intersects(Lnet/minecraft/world/phys/AABB;)Z"))
    private boolean seamless$reachNearestCopy(AABB reach, AABB hitbox, Operation<Boolean> original, LivingEntity target) {
        Entity self = (Entity) (Object) this;
        return original.call(reach, hitbox.move(SeamWrap.nearX(self, target.getX()) - target.getX(), 0, SeamWrap.nearZ(self, target.getZ()) - target.getZ()));
    }

    @WrapOperation(method = "isWithinRestriction(Lnet/minecraft/core/BlockPos;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;distSqr(Lnet/minecraft/core/Vec3i;)D"))
    private double seamless$homeRange(BlockPos home, Vec3i pos, Operation<Double> original) {
        Entity self = (Entity) (Object) this;
        return original.call(SeamWrap.near(self, home), SeamWrap.near(self, new BlockPos(pos)));
    }
}
