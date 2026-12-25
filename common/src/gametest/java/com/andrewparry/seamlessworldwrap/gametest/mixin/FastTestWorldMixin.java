package com.andrewparry.seamlessworldwrap.gametest.mixin;

import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The test world is thrown away, so don't wait for the disk after every chunk (it takes minutes). */
@Mixin(MinecraftServer.class)
public abstract class FastTestWorldMixin {

    @Inject(method = "forceSynchronousWrites", at = @At("HEAD"), cancellable = true)
    private void seamless$noSync(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}
