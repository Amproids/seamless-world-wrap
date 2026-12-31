package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.andrewparry.seamlessworldwrap.wrap.SeamNavigation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Paths lead to the nearest copy of the target, so they can run straight across an edge. When the mob
 * crosses and is moved back into range, its path moves with it. */
@Mixin(PathNavigation.class)
public abstract class PathNavigationMixin implements SeamNavigation {

    @Shadow
    @Final
    protected Mob mob;

    @Shadow
    protected Path path;

    @Shadow
    private BlockPos targetPos;

    @ModifyVariable(method = "createPath(Ljava/util/Set;IZIF)Lnet/minecraft/world/level/pathfinder/Path;", at = @At("HEAD"), argsOnly = true)
    private Set<BlockPos> seamless$nearestCopies(Set<BlockPos> targets) {
        for (BlockPos target : targets) {
            if (SeamWrap.near(mob, target) != target) {
                Set<BlockPos> near = new HashSet<>();
                targets.forEach(pos -> near.add(SeamWrap.near(mob, pos)));
                return near;
            }
        }
        return targets;
    }

    @Override
    public void seamless$shiftPath(int sx, int sz) {
        if (targetPos != null) {
            targetPos = targetPos.offset(-sx, 0, -sz);
        }
        if (path == null) {
            return;
        }
        List<Node> nodes = new ArrayList<>(path.getNodeCount());
        for (int i = 0; i < path.getNodeCount(); i++) {
            Node node = path.getNode(i);
            nodes.add(node.cloneAndMove(node.x - sx, node.y, node.z - sz));
        }
        Path moved = new Path(nodes, path.getTarget().offset(-sx, 0, -sz), path.canReach());
        moved.setNextNodeIndex(path.getNextNodeIndex());
        path = moved;
    }
}
