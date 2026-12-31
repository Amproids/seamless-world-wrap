package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.Mixin;

/** Breezes know when something is close across an edge. */
@Mixin(Breeze.class)
public abstract class BreezeMixin {

    @ModifyVariable(method = "withinInnerCircleRange", at = @At("HEAD"), argsOnly = true)
    private Vec3 seamless$nearPlace(Vec3 place) {
        return SeamWrap.near((Entity) (Object) this, place);
    }
}
