package com.andrewparry.seamlessworldwrap.gametest;

import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;

import java.util.Collection;

/** Hands the shared tests to Fabric. */
public class FabricWrapGameTests {

    @GameTestGenerator
    public Collection<TestFunction> tests() {
        return WrapGameTests.all();
    }
}
