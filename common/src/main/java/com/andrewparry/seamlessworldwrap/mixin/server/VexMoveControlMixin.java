package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/** Vexes face the nearest copy of their target. */
@Mixin(targets = "net.minecraft.world.entity.monster.Vex$VexMoveControl")
public abstract class VexMoveControlMixin extends MoveControl {

    private VexMoveControlMixin(Mob mob) {
        super(mob);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;atan2(DD)D"))
    private double seamless$faceShortWay(double x, double z, com.llamalad7.mixinextras.injector.wrapoperation.Operation<Double> original) {
        return original.call(SeamWrap.shortX(mob.level(), x), SeamWrap.shortZ(mob.level(), z));
    }
}
