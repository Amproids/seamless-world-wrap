package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.monster.breeze.LongJump;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.Mixin;

/** Breezes jump the short way. */
@Mixin(LongJump.class)
public abstract class BreezeLongJumpMixin {

    @ModifyVariable(method = "calculateOptimalJumpVector", at = @At("HEAD"), argsOnly = true)
    private static Vec3 seamless$nearLanding(Vec3 landing, @Local(argsOnly = true) Breeze breeze) {
        return SeamWrap.near(breeze, landing);
    }
}
