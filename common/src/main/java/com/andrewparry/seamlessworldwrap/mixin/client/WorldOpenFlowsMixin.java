package com.andrewparry.seamlessworldwrap.mixin.client;

import com.andrewparry.seamlessworldwrap.WorldWrapState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A world with damaged wrap settings gets a message in the world list. Its server would refuse to start, which looks like a crash. */
@Mixin(WorldOpenFlows.class)
public abstract class WorldOpenFlowsMixin {

    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "openWorldLoadLevelData", at = @At("HEAD"), cancellable = true)
    private void seamless$refuseDamagedSettings(LevelStorageSource.LevelStorageAccess levelStorage, Runnable onFail, CallbackInfo ci) {
        if (WorldWrapState.isDamaged(levelStorage.getLevelPath(LevelResource.ROOT))) {
            levelStorage.safeClose();
            minecraft.setScreen(new AlertScreen(onFail,
                    Component.translatable("seamless_world_wrap.damaged.title"),
                    Component.translatable("seamless_world_wrap.damaged.description", levelStorage.getLevelId(), WorldWrapState.FILE_NAME)));
            ci.cancel();
        }
    }
}
