package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.Mixin;

import java.util.ArrayList;
import java.util.List;

/** Distances are measured to the nearest copy, so range checks (targeting, despawning, following) work across an edge. */
@Mixin(Entity.class)
public abstract class EntityDistanceMixin {

    @ModifyVariable(method = "distanceToSqr(DDD)D", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private double seamless$nearX(double x) {
        return SeamWrap.nearX((Entity) (Object) this, x);
    }

    @ModifyVariable(method = "distanceToSqr(DDD)D", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private double seamless$nearZ(double z) {
        return SeamWrap.nearZ((Entity) (Object) this, z);
    }

    @ModifyVariable(method = "distanceToSqr(Lnet/minecraft/world/phys/Vec3;)D", at = @At("HEAD"), argsOnly = true)
    private Vec3 seamless$near(Vec3 pos) {
        return SeamWrap.near((Entity) (Object) this, pos);
    }

    @Inject(method = "distanceTo", at = @At("HEAD"), cancellable = true)
    private void seamless$distanceTo(Entity other, CallbackInfoReturnable<Float> cir) {
        Entity self = (Entity) (Object) this;
        if (SeamWrap.nearX(self, other.getX()) != other.getX() || SeamWrap.nearZ(self, other.getZ()) != other.getZ()) {
            cir.setReturnValue((float) Math.sqrt(self.distanceToSqr(other)));
        }
    }

    @WrapOperation(method = "closerThan(Lnet/minecraft/world/entity/Entity;D)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;position()Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 seamless$nearPosition(Entity other, Operation<Vec3> original) {
        return SeamWrap.near((Entity) (Object) this, original.call(other));
    }

    @WrapOperation(method = {"closerThan(Lnet/minecraft/world/entity/Entity;DD)Z", "push(Lnet/minecraft/world/entity/Entity;)V"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getX()D"))
    private double seamless$nearOtherX(Entity other, Operation<Double> original) {
        return SeamWrap.nearX((Entity) (Object) this, original.call(other));
    }

    @WrapOperation(method = {"closerThan(Lnet/minecraft/world/entity/Entity;DD)Z", "push(Lnet/minecraft/world/entity/Entity;)V"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getZ()D"))
    private double seamless$nearOtherZ(Entity other, Operation<Double> original) {
        return SeamWrap.nearZ((Entity) (Object) this, original.call(other));
    }

    @ModifyVariable(method = "lookAt", at = @At("HEAD"), argsOnly = true)
    private Vec3 seamless$lookShortWay(Vec3 target) {
        return SeamWrap.near((Entity) (Object) this, target);
    }

    /** Boats and shulkers across an edge are solid where their nearest copy is. */
    @WrapOperation(method = "collide", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getEntityCollisions(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private List<VoxelShape> seamless$nearCollisions(Level level, Entity self, AABB box, Operation<List<VoxelShape>> original) {
        List<VoxelShape> shapes = original.call(level, self, box);
        if (shapes.isEmpty() || SeamWrap.of(level) == null) {
            return shapes;
        }
        List<VoxelShape> near = new ArrayList<>(shapes.size());
        for (VoxelShape shape : shapes) {
            AABB bounds = shape.bounds();
            AABB moved = SeamWrap.near(self, bounds);
            near.add(moved == bounds ? shape : shape.move(moved.minX - bounds.minX, 0, moved.minZ - bounds.minZ));
        }
        return near;
    }
}
