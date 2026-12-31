package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** A vibration comes from the copy of its source nearest the listener, so distance, walls and direction are right. */
@Mixin(VibrationSystem.Listener.class)
public abstract class VibrationListenerMixin {

    @Shadow
    @Final
    private VibrationSystem system;

    @ModifyVariable(method = {"handleGameEvent", "forceScheduleVibration"}, at = @At("HEAD"), argsOnly = true)
    private Vec3 seamless$nearSource(Vec3 event, @Local(argsOnly = true) ServerLevel level) {
        return system.getVibrationUser().getPositionSource().getPosition(level)
                .map(listener -> SeamWrap.near(level, event, listener.x, listener.z)).orElse(event);
    }
}
