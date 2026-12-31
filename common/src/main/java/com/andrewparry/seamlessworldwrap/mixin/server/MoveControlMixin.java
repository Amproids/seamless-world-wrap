package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Mobs walk or fly toward the nearest copy of where they want to go. */
@Mixin(MoveControl.class)
public abstract class MoveControlMixin {

    @Shadow
    @Final
    protected Mob mob;

    @ModifyVariable(method = "setWantedPosition", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private double seamless$nearX(double x) {
        return SeamWrap.nearX(mob, x);
    }

    @ModifyVariable(method = "setWantedPosition", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private double seamless$nearZ(double z) {
        return SeamWrap.nearZ(mob, z);
    }
}
