package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.ai.util.AirRandomPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.Mixin;

/** Flying mobs heading for a place use its nearest copy. */
@Mixin(AirRandomPos.class)
public abstract class AirRandomPosMixin {

    @ModifyVariable(method = "getPosTowards", at = @At("HEAD"), argsOnly = true)
    private static Vec3 seamless$nearPlace(Vec3 place, @Local(argsOnly = true) PathfinderMob mob) {
        return SeamWrap.near(mob, place);
    }
}
