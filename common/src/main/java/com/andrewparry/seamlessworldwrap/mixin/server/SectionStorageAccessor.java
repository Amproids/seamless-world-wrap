package com.andrewparry.seamlessworldwrap.mixin.server;

import net.minecraft.world.level.chunk.storage.SectionStorage;
import net.minecraft.world.level.LevelHeightAccessor;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(SectionStorage.class)
public interface SectionStorageAccessor {

    @Accessor("levelHeightAccessor")
    LevelHeightAccessor seamless$level();
}
