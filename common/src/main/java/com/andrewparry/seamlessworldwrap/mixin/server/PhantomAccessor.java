package com.andrewparry.seamlessworldwrap.mixin.server;

import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Phantom.class)
public interface PhantomAccessor {

    @Accessor("moveTargetPoint")
    Vec3 seamless$getMoveTargetPoint();

    @Accessor("moveTargetPoint")
    void seamless$setMoveTargetPoint(Vec3 point);
}
