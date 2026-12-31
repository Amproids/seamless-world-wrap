package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.Mixin;

/** Phantoms don't use paths: they fly at a point. Use the copy of that point nearest the phantom. */
@Mixin(targets = "net.minecraft.world.entity.monster.Phantom$PhantomMoveControl")
public abstract class PhantomMoveControlMixin extends MoveControl {

    private PhantomMoveControlMixin(Mob mob) {
        super(mob);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void seamless$flyShortWay(CallbackInfo ci) {
        PhantomAccessor phantom = (PhantomAccessor) mob;
        phantom.seamless$setMoveTargetPoint(SeamWrap.near(mob, phantom.seamless$getMoveTargetPoint()));
    }
}
