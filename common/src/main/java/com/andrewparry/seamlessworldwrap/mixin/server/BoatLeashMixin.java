package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A leashed boat is pulled toward the nearest copy of whoever holds the lead. */
@Mixin(Boat.class)
public abstract class BoatLeashMixin {

    @WrapOperation(method = "elasticRangeLeashBehaviour", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;position()Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 seamless$nearHolder(Entity holder, Operation<Vec3> original) {
        return SeamWrap.near((Entity) (Object) this, original.call(holder));
    }
}
