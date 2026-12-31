package com.andrewparry.seamlessworldwrap.gametest;

import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.andrewparry.seamlessworldwrap.WrapSettings;
import com.andrewparry.seamlessworldwrap.gametest.MobGameTests.Edge;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.state.properties.SculkSensorPhase;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.LightLayer;

import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;

/** Things tied to a place: light, portals, job sites, vibrations, and which chunks count as near a player. */
final class PlaceGameTests {

    private PlaceGameTests() {
    }

    static List<TestFunction> all() {
        return List.of(
                test("torch_light_crosses_edge", 200, PlaceGameTests::blockLight),
                test("sky_light_crosses_edge", 200, PlaceGameTests::skyLight),
                test("generated_light_matches_at_edge", 600, PlaceGameTests::generatedLight),
                test("portal_found_across_edge", 100, PlaceGameTests::portal),
                test("villager_takes_job_across_edge", 1200, PlaceGameTests::villager),
                test("sculk_sensor_hears_across_edge", 300, PlaceGameTests::sculkSensor),
                test("chunks_across_edge_are_near_player", 100, PlaceGameTests::chunkDistance),
                test("mob_across_edge_stays", 100, PlaceGameTests::despawn));
    }

    private interface Body {
        void run(GameTestHelper helper);
    }

    private static TestFunction test(String name, int ticks, Body body) {
        return new TestFunction("wrap_places", name, WrapGameTests.STRUCTURE, ticks, 0L, true, body::run);
    }

    private static void blockLight(GameTestHelper helper) {
        Edge edge = new Edge(helper, 1, 0, -120);
        BlockPos lamp = BlockPos.containing(edge.at(-0.5));
        BlockPos far = BlockPos.containing(edge.at(3.5));
        BlockPos farAlias = far.east(edge.wrap.width());
        boolean[] lit = {false};
        edge.level.setBlockAndUpdate(lamp, Blocks.GLOWSTONE.defaultBlockState());
        helper.succeedWhen(() -> {
            int light = edge.level.getBrightness(LightLayer.BLOCK, far);
            if (!lit[0]) {
                helper.assertTrue(light == 11, "4 blocks from glowstone the light should be 11, but is " + light);
                int alias = edge.level.getBrightness(LightLayer.BLOCK, farAlias);
                helper.assertTrue(alias == 11, "Seen from the near side, the same block's light should be 11, but is " + alias);
                lit[0] = true;
                edge.level.removeBlock(lamp, false);
            }
            helper.assertTrue(edge.level.getBrightness(LightLayer.BLOCK, far) == 0, "The light should go away with the glowstone, but is still " + light);
        });
    }

    /** A closed tunnel across the edge with its only opening on the near side. */
    private static void skyLight(GameTestHelper helper) {
        Edge edge = new Edge(helper, 1, 0, -160);
        BlockPos start = BlockPos.containing(edge.at(-5.5));
        for (int i = 0; i <= 10; i++) {
            BlockPos inside = start.east(i);
            edge.level.setBlockAndUpdate(inside.above(), Blocks.STONE.defaultBlockState());
            edge.level.setBlockAndUpdate(inside.north(), Blocks.STONE.defaultBlockState());
            edge.level.setBlockAndUpdate(inside.south(), Blocks.STONE.defaultBlockState());
        }
        edge.level.setBlockAndUpdate(start.east(10), Blocks.STONE.defaultBlockState());
        helper.succeedWhen(() -> {
            int light = edge.level.getBrightness(LightLayer.SKY, BlockPos.containing(edge.at(3.5)));
            helper.assertTrue(light == 5, "10 blocks into the tunnel the sky light should be 5, but is " + light);
        });
    }

    /** Real Nether terrain: light that lava gives off on one side has to reach the other, with no step between them. */
    static void generatedLight(GameTestHelper helper) {
        ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        WrapSettings wrap = SeamWrap.of(nether);
        int count = Math.min(8, wrap.heightChunks());
        for (int i = 0; i < count; i++) {
            nether.getChunk(wrap.minChunkX(), wrap.minChunkZ() + i);
            nether.getChunk(wrap.minChunkX() + wrap.widthChunks() - 1, wrap.minChunkZ() + i);
        }
        helper.succeedWhen(() -> {
            int pairs = 0;
            int lit = 0;
            for (BlockPos west : BlockPos.betweenClosed(wrap.minX(), 1, wrap.minZ(), wrap.minX(), 120, wrap.minZ() + count * 16 - 1)) {
                BlockPos east = west.east(wrap.width() - 1);
                if (nether.getBlockState(west).isAir() && nether.getBlockState(east).isAir()) {
                    int a = nether.getBrightness(LightLayer.BLOCK, west);
                    int b = nether.getBrightness(LightLayer.BLOCK, east);
                    pairs++;
                    lit += a > 0 ? 1 : 0;
                    helper.assertTrue(Math.abs(a - b) <= 1, "Light jumps from " + b + " to " + a + " across the edge at " + west);
                }
            }
            helper.assertTrue(pairs > 100 && lit > 20, "Too little to compare: " + pairs + " air blocks, " + lit + " lit");
        });
    }

    private static void portal(GameTestHelper helper) {
        Edge edge = new Edge(helper, 1, 0, -200);
        BlockPos portal = BlockPos.containing(edge.at(3.5));
        edge.level.setBlock(portal, Blocks.NETHER_PORTAL.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        var found = edge.level.getPortalForcer().findClosestPortalPosition(BlockPos.containing(edge.at(-3.5)), true, edge.level.getWorldBorder());
        edge.level.setBlock(portal, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        helper.assertTrue(found.isPresent() && found.get().equals(portal), "The portal across the edge should be found at " + portal + ", but found " + found);
        helper.succeed();
    }

    private static void villager(GameTestHelper helper) {
        Edge edge = new Edge(helper, 1, 0, -240);
        edge.level.setBlockAndUpdate(BlockPos.containing(edge.at(4.5)), Blocks.COMPOSTER.defaultBlockState());
        Villager villager = edge.spawn(EntityType.VILLAGER, -4);
        helper.succeedWhen(() -> {
            helper.assertTrue(villager.getVillagerData().getProfession() == VillagerProfession.FARMER,
                    "The villager at " + villager.position() + " should become a farmer, but is a " + villager.getVillagerData().getProfession());
            villager.discard();
        });
    }

    private static void sculkSensor(GameTestHelper helper) {
        Edge edge = new Edge(helper, 1, 0, -280);
        BlockPos sensor = BlockPos.containing(edge.at(3.5));
        edge.level.setBlockAndUpdate(sensor, Blocks.SCULK_SENSOR.defaultBlockState());
        helper.succeedWhen(() -> {
            if (edge.level.getGameTime() % 20 == 0) {
                edge.level.gameEvent(null, GameEvent.EXPLODE, edge.at(-3.5));
            }
            helper.assertTrue(edge.level.getBlockState(sensor).getValue(SculkSensorBlock.PHASE) == SculkSensorPhase.ACTIVE,
                    "The sensor should hear something 7 blocks away across the edge");
        });
    }

    /** Mob spawning and random ticks (crops growing) only happen in chunks near a player. */
    private static void chunkDistance(GameTestHelper helper) {
        Edge edge = new Edge(helper, 1, 0, -320);
        Mob mob = edge.spawn(EntityType.PIG, 5);
        mob.setNoAi(true);
        double distance;
        try {
            Method method = ChunkMap.class.getDeclaredMethod("euclideanDistanceSquared", ChunkPos.class, Entity.class);
            method.setAccessible(true);
            distance = Math.sqrt((double) method.invoke(null, new ChunkPos(BlockPos.containing(edge.at(-5))), mob));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        mob.discard();
        helper.assertTrue(distance < 20, "A chunk just across the edge should be less than 20 blocks away, but counts as " + distance);
        helper.succeed();
    }

    private static void despawn(GameTestHelper helper) {
        Edge edge = new Edge(helper, 1, 0, -360);
        Mob mob = EntityType.HUSK.create(edge.level);
        mob.setPos(edge.at(-5));
        ServerPlayer player = new ServerPlayer(edge.level.getServer(), edge.level,
                new GameProfile(UUID.randomUUID(), "despawn-test"), ClientInformation.createDefault());
        player.setPos(edge.at(5));
        edge.level.players().add(player);
        try {
            mob.checkDespawn();
        } finally {
            edge.level.players().remove(player);
        }
        helper.assertTrue(!mob.isRemoved(), "A mob 10 blocks from a player across the edge should stay");
        helper.succeed();
    }
}
