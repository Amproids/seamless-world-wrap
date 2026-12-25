package com.andrewparry.seamlessworldwrap.gametest;

import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

import java.util.Collection;

/** Hands the shared tests to NeoForge. */
@Mod("seamless_world_wrap_test")
public class NeoForgeWrapGameTests {

    public NeoForgeWrapGameTests(IEventBus modBus) {
        modBus.addListener(RegisterGameTestsEvent.class, event -> event.register(NeoForgeWrapGameTests.class));
    }

    @GameTestGenerator
    public static Collection<TestFunction> tests() {
        return WrapGameTests.all();
    }
}
