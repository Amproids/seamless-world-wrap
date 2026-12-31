package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromBlockMemory;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/** Villagers walk to a bed or job the short way. */
@Mixin(SetWalkTargetFromBlockMemory.class)
public abstract class SetWalkTargetFromBlockMemoryMixin {

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;distManhattan(Lnet/minecraft/core/Vec3i;)I"))
    private static int seamless$nearPlace(BlockPos place, Vec3i from, Operation<Integer> original, @Local(argsOnly = true) ServerLevel level) {
        return original.call(SeamWrap.near(level, place, from.getX(), from.getZ()), from);
    }
}
