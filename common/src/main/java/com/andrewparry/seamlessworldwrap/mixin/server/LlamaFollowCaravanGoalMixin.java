package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.ai.goal.LlamaFollowCaravanGoal;
import net.minecraft.world.entity.animal.horse.Llama;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Llamas in a caravan follow the one ahead the short way. */
@Mixin(LlamaFollowCaravanGoal.class)
public abstract class LlamaFollowCaravanGoalMixin {

    @Shadow
    @Final
    public Llama llama;

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/horse/Llama;getX()D"))
    private double seamless$nearX(Llama other, Operation<Double> original) {
        return SeamWrap.nearX(llama, original.call(other));
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/horse/Llama;getZ()D"))
    private double seamless$nearZ(Llama other, Operation<Double> original) {
        return SeamWrap.nearZ(llama, original.call(other));
    }
}
