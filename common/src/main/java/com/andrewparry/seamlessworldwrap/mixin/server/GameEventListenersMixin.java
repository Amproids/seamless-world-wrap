package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.gameevent.EuclideanGameEventListenerRegistry;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Optional;

/** Sculk sensors, shriekers, wardens and allays hear things across an edge. */
@Mixin(EuclideanGameEventListenerRegistry.class)
public abstract class GameEventListenersMixin {

    @WrapOperation(method = "getPostableListenerPosition", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/gameevent/PositionSource;getPosition(Lnet/minecraft/world/level/Level;)Ljava/util/Optional;"))
    private static Optional<Vec3> seamless$nearListener(PositionSource source, Level level, Operation<Optional<Vec3>> original,
                                                        @Local(argsOnly = true) Vec3 event) {
        return original.call(source, level).map(listener -> SeamWrap.near(level, listener, event.x, event.z));
    }
}
