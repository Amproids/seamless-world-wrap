package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamShifter;
import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.andrewparry.seamlessworldwrap.wrap.SeamWrapHolder;
import com.andrewparry.seamlessworldwrap.WrapSettings;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.ticks.LevelTicks;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {

    @Shadow
    @Final
    private LevelTicks<Block> blockTicks;

    @Shadow
    @Final
    private LevelTicks<Fluid> fluidTicks;

    @Shadow
    @Final
    private PersistentEntitySectionManager<Entity> entityManager;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void seamless$initWrap(CallbackInfo ci) {
        var wrap = SeamWrap.of((ServerLevel) (Object) this);
        ((SeamWrapHolder) blockTicks).seamless$setWrap(wrap);
        ((SeamWrapHolder) fluidTicks).seamless$setWrap(wrap);
        ((SeamWrapHolder) ((ServerLevel) (Object) this).getWorldBorder()).seamless$setWrap(wrap);
        ((SeamWrapHolder) ((PersistentEntitySectionManagerAccessor) entityManager).seamless$sectionStorage()).seamless$setWrap(wrap);
    }

    /** After an entity (and its passengers) finished its tick, move it back if it crossed a seam. */
    @Inject(method = "tickNonPassenger", at = @At("TAIL"))
    private void seamless$shiftAfterTick(Entity entity, CallbackInfo ci) {
        WrapSettings wrap = SeamWrap.of((ServerLevel) (Object) this);
        if (wrap != null && !entity.isRemoved()) {
            SeamShifter.shiftIntoRange(entity, wrap);
        }
    }

    /** Particles go to every player in range, also across an edge. */
    @WrapOperation(method = "sendParticles(Lnet/minecraft/server/level/ServerPlayer;ZDDDLnet/minecraft/network/protocol/Packet;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;closerToCenterThan(Lnet/minecraft/core/Position;D)Z"))
    private boolean seamless$particlesAcross(BlockPos player, Position particles, double distance, Operation<Boolean> original) {
        return original.call(SeamWrap.near((ServerLevel) (Object) this, player, particles.x(), particles.z()), particles, distance);
    }

    /** So do the cracks in a block someone is breaking. */
    @WrapOperation(method = "destroyBlockProgress", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getX()D"))
    private double seamless$cracksNearX(ServerPlayer player, Operation<Double> original, @Local(argsOnly = true) BlockPos pos) {
        return pos.getX() + SeamWrap.shortX(player.level(), original.call(player) - pos.getX());
    }

    @WrapOperation(method = "destroyBlockProgress", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getZ()D"))
    private double seamless$cracksNearZ(ServerPlayer player, Operation<Double> original, @Local(argsOnly = true) BlockPos pos) {
        return pos.getZ() + SeamWrap.shortZ(player.level(), original.call(player) - pos.getZ());
    }
}
