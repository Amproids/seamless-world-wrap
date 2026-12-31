package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.Mixin;

/** Eyes of ender fly the short way to the stronghold. */
@Mixin(EyeOfEnder.class)
public abstract class EyeOfEnderMixin {

    @ModifyVariable(method = "signalTo", at = @At("HEAD"), argsOnly = true)
    private BlockPos seamless$nearStronghold(BlockPos pos) {
        return SeamWrap.near((Entity) (Object) this, pos);
    }
}
