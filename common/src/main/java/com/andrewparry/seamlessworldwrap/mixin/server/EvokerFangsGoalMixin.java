package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

/** Evokers send their fangs toward the nearest copy of their target. */
@Mixin(targets = "net.minecraft.world.entity.monster.Evoker$EvokerAttackSpellGoal")
public abstract class EvokerFangsGoalMixin {

    @WrapOperation(method = "performSpellCasting", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;atan2(DD)D"))
    private double seamless$aimShortWay(double z, double x, Operation<Double> original, @Local LivingEntity target) {
        return original.call(SeamWrap.shortZ(target.level(), z), SeamWrap.shortX(target.level(), x));
    }
}
