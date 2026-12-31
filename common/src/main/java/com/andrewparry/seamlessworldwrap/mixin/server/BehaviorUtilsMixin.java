package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.Mixin;

/** Items are thrown toward the nearest copy of who they are for. */
@Mixin(BehaviorUtils.class)
public abstract class BehaviorUtilsMixin {

    @ModifyVariable(method = "throwItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;F)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static Vec3 seamless$throwShortWay(Vec3 to, @Local(argsOnly = true) LivingEntity thrower) {
        return SeamWrap.near(thrower, to);
    }
}
