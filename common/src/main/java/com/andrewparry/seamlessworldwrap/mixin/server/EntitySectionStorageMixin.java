package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.andrewparry.seamlessworldwrap.wrap.SeamWrapHolder;
import com.andrewparry.seamlessworldwrap.WrapSettings;
import net.minecraft.core.SectionPos;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.level.entity.EntitySectionStorage;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;

/**
 * An entity can be past a seam for part of a tick; it still belongs to the canonical section, so it
 * keeps ticking and stays visible instead of landing in a section of an unloaded alias chunk.
 */
@Mixin(EntitySectionStorage.class)
public abstract class EntitySectionStorageMixin<T extends EntityAccess> implements SeamWrapHolder {

    /** Entities belong to the chunk their feet are in, so ones up to this far outside a box can still touch it (same as the game). */
    @Unique
    private static final double SEARCH_MARGIN = 2;

    @Unique
    private WrapSettings seamless$wrap;

    @Shadow
    public abstract void forEachAccessibleNonEmptySection(AABB box, AbortableIterationConsumer<EntitySection<T>> consumer);

    @Override
    public WrapSettings seamless$wrap() {
        return seamless$wrap;
    }

    @Override
    public void seamless$setWrap(WrapSettings wrap) {
        this.seamless$wrap = wrap;
    }

    @ModifyVariable(method = {"getOrCreateSection", "getSection", "remove"}, at = @At("HEAD"), argsOnly = true)
    private long seamless$canonicalSection(long sectionPos) {
        if (seamless$wrap == null) {
            return sectionPos;
        }
        int x = SectionPos.x(sectionPos);
        int z = SectionPos.z(sectionPos);
        int wx = seamless$wrap.wrapChunkX(x);
        int wz = seamless$wrap.wrapChunkZ(z);
        return wx == x && wz == z ? sectionPos : SectionPos.asLong(wx, SectionPos.y(sectionPos), wz);
    }

    /** Every search for entities in a box ends up here. Past an edge, the box continues on the other side. */
    @Inject(method = "getEntities(Lnet/minecraft/world/phys/AABB;Lnet/minecraft/util/AbortableIterationConsumer;)V", at = @At("HEAD"), cancellable = true)
    private void seamless$searchAcross(AABB box, AbortableIterationConsumer<T> consumer, CallbackInfo ci) {
        if (seamless$wrap != null && SeamWrap.reachesPastEdge(seamless$wrap, box.inflate(SEARCH_MARGIN, 0, SEARCH_MARGIN))) {
            ci.cancel();
            AbortableIterationConsumer<T> once = seamless$once(consumer);
            seamless$forEachCopy(box, (section, copy) -> section.getEntities(copy, once));
        }
    }

    @Inject(method = "getEntities(Lnet/minecraft/world/level/entity/EntityTypeTest;Lnet/minecraft/world/phys/AABB;Lnet/minecraft/util/AbortableIterationConsumer;)V",
            at = @At("HEAD"), cancellable = true)
    private <U extends T> void seamless$searchTypeAcross(EntityTypeTest<T, U> type, AABB box, AbortableIterationConsumer<U> consumer, CallbackInfo ci) {
        if (seamless$wrap != null && SeamWrap.reachesPastEdge(seamless$wrap, box.inflate(SEARCH_MARGIN, 0, SEARCH_MARGIN))) {
            ci.cancel();
            AbortableIterationConsumer<U> once = seamless$once(consumer);
            seamless$forEachCopy(box, (section, copy) -> section.getEntities(type, copy, once));
        }
    }

    /** In a small world a box can cover the same entity more than once; report it only the first time. */
    @Unique
    private static <E> AbortableIterationConsumer<E> seamless$once(AbortableIterationConsumer<E> consumer) {
        Set<E> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        return entity -> seen.add(entity) ? consumer.accept(entity) : AbortableIterationConsumer.Continuation.CONTINUE;
    }

    @Unique
    private void seamless$forEachCopy(AABB box, BiFunction<EntitySection<T>, AABB, AbortableIterationConsumer.Continuation> search) {
        List<AABB> copies = new ArrayList<>();
        copies.add(box);
        for (int[] shift : SeamWrap.aliasShifts(seamless$wrap)) {
            AABB copy = box.move(shift[0], 0, shift[1]);
            if (SeamWrap.touchesWorld(seamless$wrap, copy.inflate(SEARCH_MARGIN, 0, SEARCH_MARGIN))) {
                copies.add(copy);
            }
        }
        boolean[] stop = {false};
        for (AABB copy : copies) {
            forEachAccessibleNonEmptySection(copy, section -> {
                AbortableIterationConsumer.Continuation next = search.apply(section, copy);
                stop[0] |= next.shouldAbort();
                return next;
            });
            if (stop[0]) {
                return;
            }
        }
    }
}
