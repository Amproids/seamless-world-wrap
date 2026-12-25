package com.andrewparry.seamlessworldwrap.gametest;

import com.andrewparry.seamlessworldwrap.WorldWrapOptions;
import com.andrewparry.seamlessworldwrap.WrapSettings;
import com.andrewparry.seamlessworldwrap.worldgen.PortalScale;
import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.google.gson.JsonObject;
import com.mojang.serialization.Lifecycle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.OptionalLong;
import java.util.function.Consumer;

/**
 * Automated checks that run inside a real server, the same list on every loader. The test world's
 * settings are in common/src/gametest/config. Each one fills a square in TESTING.md.
 */
public final class WrapGameTests {

    private static final String STRUCTURE = "seamless_world_wrap_test:empty";

    private WrapGameTests() {
    }

    public static List<TestFunction> all() {
        return List.of(
                test("nether_auto_size", WrapGameTests::netherAutoSize),
                test("nether_auto_reads_portal_scale", WrapGameTests::netherAutoReadsPortalScale),
                test("saved_settings", WrapGameTests::savedSettings),
                test("old_world_keeps_eighth_size_nether", WrapGameTests::oldWorldKeepsEighthSizeNether),
                test("nether_custom_size_from_config", WrapGameTests::netherCustomSizeFromConfig),
                test("portals_follow_the_sizes", WrapGameTests::portalsFollowTheSizes),
                test("portal_search_past_the_edge", WrapGameTests::portalSearchPastTheEdge));
    }

    private static TestFunction test(String name, Consumer<GameTestHelper> body) {
        return new TestFunction("wrap", name, STRUCTURE, 100, 0L, true, helper -> {
            body.accept(helper);
            helper.succeed();
        });
    }

    private static void netherAutoSize(GameTestHelper helper) {
        WrapSettings overworld = WrapSettings.of(true, false, 64, 128);
        checkSize(helper, overworld.nether(8), 8, 16);
        checkSize(helper, overworld.nether(1), 64, 128);
        checkSize(helper, overworld.nether(0.5), 128, 256);
        checkSize(helper, WrapSettings.of(true, true, 4, 4).nether(8), 1, 1);
        helper.assertTrue(overworld.nether(1).wrapsX() && !overworld.nether(1).wrapsZ(), "Nether should wrap in the Overworld's directions");
    }

    private static void netherAutoReadsPortalScale(GameTestHelper helper) {
        checkEquals(helper, "vanilla scale", 8.0, PortalScale.find(helper.getLevel().getServer().registryAccess()));
        checkEquals(helper, "1:1 scale", 1.0, PortalScale.find(dimensionsWithNetherScale(1)));
        checkEquals(helper, "4:1 scale", 4.0, PortalScale.find(dimensionsWithNetherScale(4)));
    }

    /** What the game has loaded when a data pack or mod changes the Nether's coordinate_scale. */
    private static RegistryAccess dimensionsWithNetherScale(double scale) {
        MappedRegistry<LevelStem> stems = new MappedRegistry<>(Registries.LEVEL_STEM, Lifecycle.stable());
        stems.register(LevelStem.OVERWORLD, new LevelStem(Holder.direct(typeWithScale(1)), null), RegistrationInfo.BUILT_IN);
        stems.register(LevelStem.NETHER, new LevelStem(Holder.direct(typeWithScale(scale)), null), RegistrationInfo.BUILT_IN);
        return new RegistryAccess.ImmutableRegistryAccess(List.of(stems.freeze()));
    }

    private static DimensionType typeWithScale(double scale) {
        return new DimensionType(OptionalLong.empty(), false, true, false, false, scale, false, true, 0, 256, 128,
                net.minecraft.tags.BlockTags.INFINIBURN_NETHER, net.minecraft.world.level.dimension.BuiltinDimensionTypes.NETHER_EFFECTS, 0.1F,
                new DimensionType.MonsterSettings(true, false, net.minecraft.util.valueproviders.ConstantInt.of(7), 15));
    }

    private static void savedSettings(GameTestHelper helper) {
        WorldWrapOptions saved = new WorldWrapOptions(WrapSettings.of(true, true, 64, 32), WrapSettings.of(true, true, 48, 96),
                WrapSettings.of(false, true, 16, 16), true, 12, -34);
        checkEquals(helper, "settings after saving and loading", saved, WorldWrapOptions.fromJson(saved.toJson()));
    }

    /** 0.1.0 saved no Nether size; those worlds were generated with a 1/8 Nether and must keep it. */
    private static void oldWorldKeepsEighthSizeNether(GameTestHelper helper) {
        JsonObject old = new WorldWrapOptions(WrapSettings.of(true, true, 64, 64), WrapSettings.of(true, true, 32, 32), null, true).toJson();
        old.remove("nether");
        checkSize(helper, WorldWrapOptions.fromJson(old).byDimension().get(Level.NETHER), 8, 8);
    }

    private static void netherCustomSizeFromConfig(GameTestHelper helper) {
        checkSize(helper, SeamWrap.of(helper.getLevel().getServer().getLevel(Level.NETHER)), 64, 64);
    }

    /** The test world's Nether is as big as its Overworld, so portals are 1:1 even though the game's scale is 8. */
    private static void portalsFollowTheSizes(GameTestHelper helper) {
        WrapSettings overworld = WrapSettings.of(true, true, 64, 64);
        WrapSettings nether = WrapSettings.of(true, true, 64, 16);
        checkEquals(helper, "X scale, same size", 1.0, PortalScale.acrossX(nether, overworld, 8));
        checkEquals(helper, "Z scale, a quarter of the size", 4.0, PortalScale.acrossZ(nether, overworld, 8));
        checkEquals(helper, "Z scale going back", 0.25, PortalScale.acrossZ(overworld, nether, 0.125));
        checkEquals(helper, "X scale on Auto", 8.0, PortalScale.acrossX(overworld.nether(8), overworld, 8));
        checkEquals(helper, "Z scale when Z doesn't wrap", 8.0,
                PortalScale.acrossZ(WrapSettings.of(true, false, 64, 64), WrapSettings.of(true, false, 64, 64), 8));

        ServerLevel netherLevel = helper.getLevel().getServer().getLevel(Level.NETHER);
        BlockPos start = createPortal(netherLevel, new BlockPos(200, 70, -300));
        DimensionTransition there = travel(netherLevel, start);
        helper.assertTrue(there.newLevel().dimension() == Level.OVERWORLD, "Portal should lead to the Overworld");
        checkNear(helper, "Overworld exit", start, there.pos(), 16);
        DimensionTransition back = travel(there.newLevel(), BlockPos.containing(there.pos()));
        checkNear(helper, "exit back in the Nether", start, back.pos(), 3);
    }

    private static void portalSearchPastTheEdge(GameTestHelper helper) {
        ServerLevel overworld = helper.getLevel().getServer().overworld();
        WrapSettings wrap = SeamWrap.of(overworld);
        BlockPos pastTheEdge = new BlockPos(300 + wrap.width(), 70, 300 - wrap.height());
        BlockPos built = createPortal(overworld, pastTheEdge);
        checkNear(helper, "portal built", new BlockPos(300, 70, 300), Vec3.atBottomCenterOf(built), 16);
        helper.assertTrue(overworld.getPortalForcer().findClosestPortalPosition(pastTheEdge, false, overworld.getWorldBorder()).isPresent(),
                "The portal should be found from past the edge");
    }

    private static BlockPos createPortal(ServerLevel level, BlockPos near) {
        return level.getPortalForcer().createPortal(near, Direction.Axis.X).orElseThrow().minCorner;
    }

    private static void checkNear(GameTestHelper helper, String what, BlockPos expected, Vec3 actual, double blocks) {
        helper.assertTrue(Math.abs(actual.x - expected.getX()) <= blocks && Math.abs(actual.z - expected.getZ()) <= blocks,
                what + ": expected near " + expected.toShortString() + ", got " + actual);
    }

    private static DimensionTransition travel(ServerLevel from, BlockPos portal) {
        Entity traveler = EntityType.PIG.create(from);
        traveler.setPos(Vec3.atBottomCenterOf(portal));
        DimensionTransition trip = ((NetherPortalBlock) Blocks.NETHER_PORTAL).getPortalDestination(from, traveler, portal);
        if (trip == null) {
            throw new IllegalStateException("The portal leads nowhere");
        }
        return trip;
    }

    private static void checkSize(GameTestHelper helper, WrapSettings actual, int widthChunks, int lengthChunks) {
        helper.assertTrue(actual != null, "Should wrap, but doesn't");
        checkEquals(helper, "width", widthChunks, actual.widthChunks());
        checkEquals(helper, "length", lengthChunks, actual.heightChunks());
    }

    private static void checkEquals(GameTestHelper helper, String what, Object expected, Object actual) {
        helper.assertTrue(expected.equals(actual), what + ": expected " + expected + ", got " + actual);
    }
}
