package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/** Sounds and other effects go to every player in range, also across an edge. */
@Mixin(PlayerList.class)
public abstract class PlayerListMixin {

    @WrapOperation(method = "broadcast", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getX()D"))
    private double seamless$nearX(ServerPlayer player, Operation<Double> original, @Local(argsOnly = true, ordinal = 0) double x) {
        return x + SeamWrap.shortX(player.level(), original.call(player) - x);
    }

    @WrapOperation(method = "broadcast", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getZ()D"))
    private double seamless$nearZ(ServerPlayer player, Operation<Double> original, @Local(argsOnly = true, ordinal = 2) double z) {
        return z + SeamWrap.shortZ(player.level(), original.call(player) - z);
    }
}
