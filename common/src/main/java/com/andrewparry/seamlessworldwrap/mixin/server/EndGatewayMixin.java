package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.WrapSettings;
import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** End gateways lead about 1,000 blocks out. If the End ends at a border before that, come out just inside it. */
@Mixin(TheEndGatewayBlockEntity.class)
public abstract class EndGatewayMixin {

    /** The game searches 16 blocks around the exit for the highest block; leave room for that. */
    private static final int MARGIN = 24;

    @ModifyReturnValue(method = "findExitPortalXZPosTentative", at = @At("RETURN"))
    private static Vec3 seamless$insideBorder(Vec3 exit, ServerLevel level, BlockPos gateway) {
        WrapSettings wrap = SeamWrap.of(level);
        if (wrap == null) {
            return exit;
        }
        return new Vec3(wrap.wrapsX() ? exit.x : inside(exit.x, wrap.minX(), wrap.width()), exit.y,
                wrap.wrapsZ() ? exit.z : inside(exit.z, wrap.minZ(), wrap.height()));
    }

    private static double inside(double value, int min, int size) {
        int margin = Math.min(MARGIN, size / 2);
        return Mth.clamp(value, min + margin, min + size - margin);
    }
}
