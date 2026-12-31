package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.SleepInBed;
import net.minecraft.world.entity.ai.behavior.WorkAtPoi;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/** Same as {@link BrainPlacesMixin}, for working and sleeping. */
@Mixin({WorkAtPoi.class, SleepInBed.class})
public abstract class BrainPlaceBehaviorsMixin {

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;closerToCenterThan(Lnet/minecraft/core/Position;D)Z"))
    private boolean seamless$nearPlace(BlockPos place, Position from, double distance, Operation<Boolean> original,
                                             @Local(argsOnly = true) ServerLevel level) {
        return original.call(SeamWrap.near(level, place, from.x(), from.z()), from, distance);
    }
}
