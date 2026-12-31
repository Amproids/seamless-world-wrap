package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetAwayFrom;
import net.minecraft.world.entity.ai.behavior.StayCloseToTarget;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/** Allays stay close to, and piglins keep away from, the nearest copy of something. */
@Mixin({StayCloseToTarget.class, SetWalkTargetAwayFrom.class})
public abstract class BrainDistancesMixin {

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;closerThan(Lnet/minecraft/core/Position;D)Z"))
    private static boolean seamless$nearTarget(Vec3 from, Position to, double distance, Operation<Boolean> original,
                                               @Local(argsOnly = true) ServerLevel level) {
        return original.call(from, SeamWrap.near(level, new Vec3(to.x(), to.y(), to.z()), from.x, from.z), distance);
    }
}
