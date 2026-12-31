package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.AssignProfessionFromJobSite;
import net.minecraft.world.entity.ai.behavior.SocializeAtBell;
import net.minecraft.world.entity.ai.behavior.StrollAroundPoi;
import net.minecraft.world.entity.ai.behavior.StrollToPoi;
import net.minecraft.world.entity.ai.behavior.StrollToPoiList;
import net.minecraft.world.entity.ai.behavior.ValidateNearbyPoi;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/** Villagers and other brain mobs know they are at (or near) their bed, job or bell when it is across an edge. */
@Mixin({StrollToPoi.class, StrollToPoiList.class, StrollAroundPoi.class, ValidateNearbyPoi.class, AssignProfessionFromJobSite.class, SocializeAtBell.class})
public abstract class BrainPlacesMixin {

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;closerToCenterThan(Lnet/minecraft/core/Position;D)Z"))
    private static boolean seamless$nearPlace(BlockPos place, Position from, double distance, Operation<Boolean> original,
                                             @Local(argsOnly = true) ServerLevel level) {
        return original.call(SeamWrap.near(level, place, from.x(), from.z()), from, distance);
    }
}
