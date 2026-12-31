package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.andrewparry.seamlessworldwrap.WrapSettings;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.lighting.LayerLightSectionStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** A section next to an edge has neighbors on the other side; they need room to store the light that reaches them. */
@Mixin(LayerLightSectionStorage.class)
public abstract class LightSectionStorageMixin {

    @Shadow
    @Final
    protected LightChunkGetter chunkSource;

    @ModifyExpressionValue(method = "updateSectionStatus", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/SectionPos;offset(JIII)J"))
    private long seamless$neighborAcrossEdge(long section) {
        WrapSettings wrap = chunkSource.getLevel() instanceof Level level ? SeamWrap.of(level) : null;
        return wrap == null ? section : SeamWrap.canonicalSection(wrap, section);
    }
}
