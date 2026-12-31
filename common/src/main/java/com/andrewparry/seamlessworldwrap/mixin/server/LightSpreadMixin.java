package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.andrewparry.seamlessworldwrap.wrap.SeamWrapHolder;
import com.andrewparry.seamlessworldwrap.WrapSettings;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.level.lighting.BlockLightEngine;
import net.minecraft.world.level.lighting.SkyLightEngine;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/** Light spreads across an edge: the block past it is the one on the other side. */
@Mixin({BlockLightEngine.class, SkyLightEngine.class})
public abstract class LightSpreadMixin {

    @ModifyExpressionValue(method = {"propagateIncrease", "propagateDecrease"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/core/BlockPos;offset(JLnet/minecraft/core/Direction;)J"))
    private long seamless$acrossEdge(long neighbor) {
        WrapSettings wrap = ((SeamWrapHolder) this).seamless$wrap();
        return wrap == null ? neighbor : SeamWrap.canonicalBlock(wrap, neighbor);
    }
}
