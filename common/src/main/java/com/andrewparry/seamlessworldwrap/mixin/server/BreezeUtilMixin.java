package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.monster.breeze.BreezeUtil;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.Mixin;

/** Breezes check for walls the short way. */
@Mixin(BreezeUtil.class)
public abstract class BreezeUtilMixin {

    @ModifyVariable(method = "hasLineOfSight", at = @At("HEAD"), argsOnly = true)
    private static Vec3 seamless$nearPlace(Vec3 place, @Local(argsOnly = true) Breeze breeze) {
        return SeamWrap.near(breeze, place);
    }
}
