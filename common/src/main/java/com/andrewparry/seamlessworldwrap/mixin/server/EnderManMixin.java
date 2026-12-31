package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/** Endermen notice a stare from across an edge, and teleport the short way to their target. */
@Mixin(EnderMan.class)
public abstract class EnderManMixin {

    @WrapOperation(method = "isLookingAtMe", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getX()D"))
    private double seamless$nearPlayerX(Player player, Operation<Double> original) {
        return SeamWrap.nearX((Entity) (Object) this, original.call(player));
    }

    @WrapOperation(method = "isLookingAtMe", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getZ()D"))
    private double seamless$nearPlayerZ(Player player, Operation<Double> original) {
        return SeamWrap.nearZ((Entity) (Object) this, original.call(player));
    }

    @WrapOperation(method = "teleportTowards", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getX()D"))
    private double seamless$nearTargetX(Entity target, Operation<Double> original) {
        return SeamWrap.nearX((Entity) (Object) this, original.call(target));
    }

    @WrapOperation(method = "teleportTowards", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getZ()D"))
    private double seamless$nearTargetZ(Entity target, Operation<Double> original) {
        return SeamWrap.nearZ((Entity) (Object) this, original.call(target));
    }
}
