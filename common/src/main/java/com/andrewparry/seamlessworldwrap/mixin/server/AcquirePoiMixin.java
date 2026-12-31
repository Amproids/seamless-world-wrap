package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.andrewparry.seamlessworldwrap.WrapSettings;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.AcquirePoi;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/** A path across an edge ends at the near copy of a bed or job site; the one to claim is at the real position. */
@Mixin(AcquirePoi.class)
public abstract class AcquirePoiMixin {

    @ModifyExpressionValue(method = "*", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/pathfinder/Path;getTarget()Lnet/minecraft/core/BlockPos;"))
    private static BlockPos seamless$realPlace(BlockPos target, @Local(argsOnly = true) ServerLevel level) {
        WrapSettings wrap = SeamWrap.of(level);
        return wrap == null ? target : SeamWrap.canonical(wrap, target);
    }
}
