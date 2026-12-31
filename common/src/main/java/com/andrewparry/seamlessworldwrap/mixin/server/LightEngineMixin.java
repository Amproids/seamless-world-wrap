package com.andrewparry.seamlessworldwrap.mixin.server;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.andrewparry.seamlessworldwrap.wrap.SeamWrapHolder;
import com.andrewparry.seamlessworldwrap.WrapSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.lighting.LightEngine;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/** Light is stored at canonical positions only, so everything that reads or updates it does so there. */
@Mixin(LightEngine.class)
public abstract class LightEngineMixin implements SeamWrapHolder {

    @Shadow
    @Final
    protected LightChunkGetter chunkSource;
    @Unique
    private WrapSettings seamless$wrap;
    @Unique
    private boolean seamless$wrapKnown;

    /** Looked up once, on first use: the level isn't ready yet when its light engine is made. */
    @Override
    public WrapSettings seamless$wrap() {
        if (!seamless$wrapKnown) {
            seamless$wrap = chunkSource.getLevel() instanceof Level level ? SeamWrap.of(level) : null;
            seamless$wrapKnown = true;
        }
        return seamless$wrap;
    }

    @Override
    public void seamless$setWrap(WrapSettings wrap) {
        seamless$wrap = wrap;
        seamless$wrapKnown = true;
    }

    @ModifyVariable(method = {"checkBlock", "getLightValue"}, at = @At("HEAD"), argsOnly = true)
    private BlockPos seamless$canonicalBlock(BlockPos pos) {
        WrapSettings wrap = seamless$wrap();
        return wrap == null ? pos : SeamWrap.canonical(wrap, pos);
    }

    @ModifyVariable(method = "getDataLayerData", at = @At("HEAD"), argsOnly = true)
    private SectionPos seamless$canonicalSection(SectionPos pos) {
        WrapSettings wrap = seamless$wrap();
        return wrap == null ? pos : SectionPos.of(SeamWrap.canonicalSection(wrap, pos.asLong()));
    }
}
