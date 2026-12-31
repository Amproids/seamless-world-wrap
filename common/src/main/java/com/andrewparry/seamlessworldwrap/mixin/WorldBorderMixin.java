package com.andrewparry.seamlessworldwrap.mixin;

import com.andrewparry.seamlessworldwrap.WrapSettings;
import com.andrewparry.seamlessworldwrap.wrap.SeamWrapHolder;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * When a dimension wraps in only one direction, the game's own world border stands at the edges of
 * the other one. The wrapped direction stays open. The border set with /worldborder still works:
 * whichever of the two is further in counts. Used by both the server and the client.
 */
@Mixin(WorldBorder.class)
public abstract class WorldBorderMixin implements SeamWrapHolder {

    @Unique
    @Nullable
    private WrapSettings seamless$wrap;

    @Shadow
    public abstract double getMinX();

    @Shadow
    public abstract double getMinZ();

    @Shadow
    public abstract double getMaxX();

    @Shadow
    public abstract double getMaxZ();

    @Override
    @Nullable
    public WrapSettings seamless$wrap() {
        return seamless$wrap;
    }

    @Override
    public void seamless$setWrap(@Nullable WrapSettings wrap) {
        seamless$wrap = wrap;
    }

    @ModifyReturnValue(method = "getMinX", at = @At("RETURN"))
    private double seamless$minX(double original) {
        WrapSettings wrap = seamless$wrap;
        return wrap == null || wrap.wrapsX() ? original : Math.max(original, wrap.minX());
    }

    @ModifyReturnValue(method = "getMaxX", at = @At("RETURN"))
    private double seamless$maxX(double original) {
        WrapSettings wrap = seamless$wrap;
        return wrap == null || wrap.wrapsX() ? original : Math.min(original, wrap.minX() + wrap.width());
    }

    @ModifyReturnValue(method = "getMinZ", at = @At("RETURN"))
    private double seamless$minZ(double original) {
        WrapSettings wrap = seamless$wrap;
        return wrap == null || wrap.wrapsZ() ? original : Math.max(original, wrap.minZ());
    }

    @ModifyReturnValue(method = "getMaxZ", at = @At("RETURN"))
    private double seamless$maxZ(double original) {
        WrapSettings wrap = seamless$wrap;
        return wrap == null || wrap.wrapsZ() ? original : Math.min(original, wrap.minZ() + wrap.height());
    }

    /** The game builds this from its own size, so build it again from the sides above. */
    @ModifyReturnValue(method = "getCollisionShape", at = @At("RETURN"))
    private VoxelShape seamless$shape(VoxelShape original) {
        WrapSettings wrap = seamless$wrap;
        if (wrap == null || wrap.wrapsX() && wrap.wrapsZ()) {
            return original;
        }
        return Shapes.join(Shapes.INFINITY, Shapes.box(
                Math.floor(getMinX()), Double.NEGATIVE_INFINITY, Math.floor(getMinZ()),
                Math.ceil(getMaxX()), Double.POSITIVE_INFINITY, Math.ceil(getMaxZ())), BooleanOp.ONLY_FIRST);
    }
}
