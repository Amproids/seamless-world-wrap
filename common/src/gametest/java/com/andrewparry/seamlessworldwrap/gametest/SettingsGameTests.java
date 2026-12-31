package com.andrewparry.seamlessworldwrap.gametest;

import com.andrewparry.seamlessworldwrap.gametest.MobGameTests.Edge;
import com.andrewparry.seamlessworldwrap.WorldWrapState;
import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.andrewparry.seamlessworldwrap.WrapSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Tests for worlds with other settings than the main test world. Each profile has a config file in
 * {@code common/src/gametest/profiles} and runs with {@code -PwrapProfile=<name>}.
 */
final class SettingsGameTests {

    private SettingsGameTests() {
    }

    static List<TestFunction> forProfile(String profile) {
        return switch (profile) {
            case "off" -> List.of(test("off_does_not_wrap", SettingsGameTests::off));
            case "eastwest" -> List.of(
                    test("only_east_west_wraps", SettingsGameTests::eastWestOnly),
                    test("light_crosses_the_wrapped_edge", SettingsGameTests::light),
                    test("border_where_it_does_not_wrap", SettingsGameTests::border),
                    test("border_stops_mobs", SettingsGameTests::borderStopsMobs),
                    test("spawn_is_inside_the_border", SettingsGameTests::spawnInside),
                    test("gateway_exit_is_inside_the_border", SettingsGameTests::gatewayInside),
                    MobGameTests.chase("mob_chases_across_the_wrapped_edge", 1, 0, 100));
            case "tiny" -> List.of(
                    test("one_chunk_light", SettingsGameTests::light),
                    test("one_chunk_search", SettingsGameTests::search),
                    test("one_chunk_dimensions", SettingsGameTests::oneChunk));
            default -> throw new IllegalArgumentException("No test profile called " + profile);
        };
    }

    private interface Body {
        void run(GameTestHelper helper);
    }

    /** Each test has its own batch, so they run one after another: in a tiny world there's only one place to be. */
    private static TestFunction test(String name, Body body) {
        return new TestFunction("wrap_settings_" + name, name, WrapGameTests.STRUCTURE, 300, 0L, true, body::run);
    }

    private static void off(GameTestHelper helper) {
        for (ServerLevel level : helper.getLevel().getServer().getAllLevels()) {
            helper.assertTrue(SeamWrap.of(level) == null, level.dimension().location() + " shouldn't wrap");
            helper.assertTrue(level.getWorldBorder().getMaxZ() > 1_000_000, level.dimension().location() + " shouldn't have a border");
        }
        ServerLevel level = helper.getLevel().getServer().overworld();
        separate(helper, level, new BlockPos(515, 150, 8), new BlockPos(515 - 1024, 150, 8));
        separate(helper, level, new BlockPos(8, 150, 515), new BlockPos(8, 150, 515 - 1024));
        helper.succeed();
    }

    private static void eastWestOnly(GameTestHelper helper) {
        ServerLevel level = helper.getLevel().getServer().overworld();
        WrapSettings wrap = SeamWrap.of(level);
        helper.assertTrue(wrap != null && wrap.wrapsX() && !wrap.wrapsZ(), "Only east-west should wrap, but the settings are " + wrap);
        BlockPos past = new BlockPos(515, 150, 8);
        level.setBlockAndUpdate(past, Blocks.GOLD_BLOCK.defaultBlockState());
        helper.assertTrue(level.getBlockState(past.west(1024)).is(Blocks.GOLD_BLOCK), "East and west should be the same place");
        level.removeBlock(past, false);
        separate(helper, level, new BlockPos(8, 150, 515), new BlockPos(8, 150, 515 - 1024));
        WrapSettings nether = WorldWrapState.forDimension(Level.NETHER);
        helper.assertTrue(nether != null && nether.wrapsX() && !nether.wrapsZ(), "The Nether should wrap the same way, but its settings are " + nether);
        helper.succeed();
    }

    private static void border(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        for (var key : List.of(Level.OVERWORLD, Level.NETHER, Level.END)) {
            WrapSettings wrap = WorldWrapState.forDimension(key);
            WorldBorder border = server.getLevel(key).getWorldBorder();
            String where = " in " + key.location() + ", but it goes from " + border.getMinX() + ", " + border.getMinZ() + " to " + border.getMaxX() + ", " + border.getMaxZ();
            helper.assertTrue(border.getMinZ() == wrap.minZ() && border.getMaxZ() == wrap.minZ() + wrap.height(), "The border should be at the north and south edges" + where);
            helper.assertTrue(border.getMinX() < -1_000_000 && border.getMaxX() > 1_000_000, "There should be no border east or west" + where);
        }
        WorldBorder border = server.overworld().getWorldBorder();
        double size = border.getSize();
        border.setSize(100);
        boolean smaller = border.getMaxZ() == 50 && border.getMaxX() == 50;
        border.setSize(size);
        helper.assertTrue(smaller, "/worldborder should still be able to make it smaller");
        helper.assertTrue(border.getMaxZ() == 512, "The border should be back at the edge, but is at " + border.getMaxZ());
        helper.succeed();
    }

    private static void borderStopsMobs(GameTestHelper helper) {
        ServerLevel level = helper.getLevel().getServer().overworld();
        Pig pig = EntityType.PIG.create(level);
        for (int side : new int[]{1, -1}) {
            pig.moveTo(8.5, 150, side * 509.5);
            for (int i = 0; i < 10; i++) {
                pig.move(MoverType.SELF, new Vec3(0, 0, side));
            }
            helper.assertTrue(Math.abs(pig.getZ()) > 510 && Math.abs(pig.getZ()) < 512, "The border should stop a pig, but it got to z " + pig.getZ());
        }
        pig.moveTo(509.5, 150, 8.5);
        for (int i = 0; i < 10; i++) {
            pig.move(MoverType.SELF, new Vec3(1, 0, 0));
        }
        helper.assertTrue(pig.getX() > 519, "Nothing should stop a pig at the wrapped edge, but it got to x " + pig.getX());
        helper.succeed();
    }

    private static void spawnInside(GameTestHelper helper) {
        ServerLevel level = helper.getLevel().getServer().overworld();
        BlockPos before = level.getSharedSpawnPos();
        level.setDefaultSpawnPos(new BlockPos(8, 100, 900), 0);
        BlockPos moved = level.getSharedSpawnPos();
        level.setDefaultSpawnPos(before, 0);
        helper.assertTrue(Math.abs(moved.getZ()) < 512, "Nobody should spawn past the border, but the spawn is at " + moved);
        helper.succeed();
    }

    private static void gatewayInside(GameTestHelper helper) {
        ServerLevel end = helper.getLevel().getServer().getLevel(Level.END);
        BlockPos pos = new BlockPos(0, 75, 96);
        end.setBlockAndUpdate(pos, Blocks.END_GATEWAY.defaultBlockState());
        Vec3 exit = ((TheEndGatewayBlockEntity) end.getBlockEntity(pos)).getPortalPosition(end, pos);
        helper.assertTrue(exit != null && Math.abs(exit.z) < 512, "A gateway shouldn't lead past the border, but goes to " + exit);
        helper.succeed();
    }

    private static void separate(GameTestHelper helper, ServerLevel level, BlockPos a, BlockPos b) {
        level.setBlockAndUpdate(a, Blocks.GOLD_BLOCK.defaultBlockState());
        boolean both = level.getBlockState(b).is(Blocks.GOLD_BLOCK);
        boolean placed = level.getBlockState(a).is(Blocks.GOLD_BLOCK);
        level.removeBlock(a, false);
        helper.assertTrue(placed, "A block should stay where it's placed: " + a);
        helper.assertTrue(!both, a + " and " + b + " should be different places");
    }

    private static void light(GameTestHelper helper) {
        Edge edge = new Edge(helper, 1, 0, 0);
        BlockPos lamp = BlockPos.containing(edge.at(-0.5));
        BlockPos far = BlockPos.containing(edge.at(3.5));
        boolean[] lit = {false};
        edge.level.setBlockAndUpdate(lamp, Blocks.GLOWSTONE.defaultBlockState());
        helper.succeedWhen(() -> {
            int light = edge.level.getBrightness(LightLayer.BLOCK, far);
            if (!lit[0]) {
                helper.assertTrue(light == 11, "4 blocks from glowstone the light should be 11, but is " + light);
                lit[0] = true;
                edge.level.removeBlock(lamp, false);
            }
            helper.assertTrue(edge.level.getBrightness(LightLayer.BLOCK, far) == 0, "The light should go away with the glowstone");
        });
    }

    private static void search(GameTestHelper helper) {
        Edge edge = new Edge(helper, 1, 0, 0);
        Pig pig = edge.spawn(EntityType.PIG, 1);
        pig.setNoAi(true);
        helper.succeedWhen(() -> {
            helper.assertTrue(edge.level.isPositionEntityTicking(pig.blockPosition()), "The chunk isn't active yet");
            for (double size : new double[]{3, 20, 100}) {
                List<Pig> found = edge.level.getEntitiesOfClass(Pig.class, new AABB(edge.at(-1), edge.at(-1)).inflate(size));
                helper.assertTrue(found.equals(List.of(pig)), "Searching " + size + " blocks around should find the pig once, but finds " + found);
            }
            pig.discard();
        });
    }

    private static void oneChunk(GameTestHelper helper) {
        for (ServerLevel level : helper.getLevel().getServer().getAllLevels()) {
            WrapSettings wrap = SeamWrap.of(level);
            if (level == helper.getLevel() && wrap == null) {
                continue; // the tests' own level
            }
            helper.assertTrue(wrap != null && wrap.widthChunks() == 1 && wrap.heightChunks() == 1,
                    level.dimension().location() + " should be 1 x 1 chunk, but is " + wrap);
            BlockPos pos = new BlockPos(3, 100, 3);
            level.setBlockAndUpdate(pos, Blocks.GOLD_BLOCK.defaultBlockState());
            helper.assertTrue(level.getBlockState(pos.offset(16 * 5, 0, -16 * 7)).is(Blocks.GOLD_BLOCK), "Every copy should show the block");
        }
        helper.succeed();
    }
}
