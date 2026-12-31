package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.andrewparry.seamlessworldwrap.WrapSettings;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.portal.PortalForcer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Comparator;
import java.util.function.ToDoubleFunction;

/**
 * A portal can lead past the edge of the other dimension (rounding at an edge, or another mod's
 * portals, which use the game's own scale). Portals are only recorded at canonical positions, so look (and build) there;
 * otherwise no portal is ever found and every trip makes a new one.
 */
@Mixin(PortalForcer.class)
public abstract class PortalForcerMixin {

    @Shadow
    @Final
    private ServerLevel level;

    @ModifyVariable(method = {"findClosestPortalPosition", "createPortal"}, at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private BlockPos seamless$canonicalExit(BlockPos pos) {
        WrapSettings wrap = SeamWrap.of(level);
        return wrap == null ? pos : SeamWrap.canonical(wrap, pos);
    }

    @WrapOperation(method = "findClosestPortalPosition", at = @At(value = "INVOKE",
            target = "Ljava/util/Comparator;comparingDouble(Ljava/util/function/ToDoubleFunction;)Ljava/util/Comparator;"))
    private Comparator<BlockPos> seamless$closestAcross(ToDoubleFunction<BlockPos> distance, Operation<Comparator<BlockPos>> original,
                                                        @Local(argsOnly = true) BlockPos exit) {
        WrapSettings wrap = SeamWrap.of(level);
        return wrap == null ? original.call(distance) : Comparator.comparingDouble(portal -> SeamWrap.distSqr(wrap, portal, exit));
    }
}
