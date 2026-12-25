package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.WrapSettings;
import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.portal.PortalForcer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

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
}
