package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.WrapSettings;
import com.andrewparry.seamlessworldwrap.worldgen.PortalScale;
import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Nether portals line up by the sizes of the two dimensions, so a Nether as big as the Overworld is 1:1. */
@Mixin(NetherPortalBlock.class)
public abstract class NetherPortalBlockMixin {

    /** Optional (require = 0): if another mod replaces this part of the portal code, let it decide instead of crashing. */
    @WrapOperation(method = "getPortalDestination", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/border/WorldBorder;clampToBounds(DDD)Lnet/minecraft/core/BlockPos;"))
    private BlockPos seamless$exitBySize(WorldBorder border, double x, double y, double z, Operation<BlockPos> original,
                                         ServerLevel level, Entity entity, BlockPos pos) {
        ServerLevel target = level.getServer().getLevel(level.dimension() == Level.NETHER ? Level.OVERWORLD : Level.NETHER);
        WrapSettings from = SeamWrap.of(level);
        WrapSettings to = SeamWrap.of(target);
        if (from == null || to == null) {
            return original.call(border, x, y, z);
        }
        double gameScale = DimensionType.getTeleportationScale(level.dimensionType(), target.dimensionType());
        return original.call(border, entity.getX() * PortalScale.acrossX(from, to, gameScale), y,
                entity.getZ() * PortalScale.acrossZ(from, to, gameScale));
    }
}
