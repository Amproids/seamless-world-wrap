package com.andrewparry.seamlessworldwrap.gametest;

import com.andrewparry.seamlessworldwrap.gametest.EntityGameTests.Scene;
import com.andrewparry.seamlessworldwrap.gametest.MobGameTests.Edge;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromBlockMemory;
import net.minecraft.world.entity.ai.behavior.SleepInBed;
import net.minecraft.world.entity.ai.behavior.StrollToPoi;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;

import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;

/** Things around a (fake) player at an edge: what they hear, pick up and hit, and the animals that follow them. */
final class PlayerGameTests {

    private PlayerGameTests() {
    }

    static List<TestFunction> all() {
        return List.of(
                withPlayer("sounds_and_particles_across_edge", -400, PlayerGameTests::soundsAndParticles),
                withPlayer("player_picks_up_and_hits_across_edge", -440, PlayerGameTests::pickUpAndHit),
                withPlayer("pet_teleports_to_owner_across_edge", -480, PlayerGameTests::pet),
                withPlayer("animal_follows_food_across_edge", -500, PlayerGameTests::tempt),
                EntityGameTests.when("villager_knows_places_across_edge", -505, PlayerGameTests::villagerPlaces),
                villagerSleeps("villager_goes_to_bed_across_edge", 500));
    }

    private static TestFunction withPlayer(String name, int along, BiConsumer<Scene, ServerPlayer> body) {
        return EntityGameTests.when(name, along, scene -> {
            ServerPlayer player = scene.helper().makeMockServerPlayerInLevel();
            try {
                body.accept(scene, player);
            } finally {
                scene.edge().level.getServer().getPlayerList().remove(player);
            }
        });
    }

    private static void soundsAndParticles(Scene scene, ServerPlayer player) {
        Edge edge = scene.edge();
        player.setPos(edge.at(-5));
        Connection connection = (Connection) MobGameTests.field(ServerCommonPacketListenerImpl.class, "connection", player.connection);
        Collection<Object> sent = ((EmbeddedChannel) MobGameTests.field(Connection.class, "channel", connection)).outboundMessages();
        sent.clear();
        Vec3 there = edge.at(5);
        edge.level.playSound(null, BlockPos.containing(there), SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 1, 1);
        edge.level.sendParticles(ParticleTypes.CLOUD, there.x, there.y, there.z, 1, 0, 0, 0, 0);
        edge.level.destroyBlockProgress(-5, BlockPos.containing(there), 5);
        for (Class<?> type : List.of(ClientboundSoundPacket.class, ClientboundLevelParticlesPacket.class, ClientboundBlockDestructionPacket.class)) {
            scene.check(sent.stream().anyMatch(type::isInstance),
                    "A player 10 blocks away across the edge should get a " + type.getSimpleName() + ", but got " + sent);
        }
    }

    private static void pickUpAndHit(Scene scene, ServerPlayer player) {
        Edge edge = scene.edge();
        player.setPos(edge.at(-0.6));
        Vec3 there = edge.at(0.6);
        ItemEntity item = new ItemEntity(edge.level, there.x, there.y, there.z, new ItemStack(Items.DIAMOND));
        item.setNoPickUpDelay();
        edge.level.addFreshEntity(item);
        Pig pig = edge.spawn(EntityType.PIG, 1.5);
        pig.setNoAi(true);
        player.doTick();
        boolean pickedUp = player.getInventory().contains(new ItemStack(Items.DIAMOND));
        boolean inReach = player.canInteractWithEntity(pig, 0);
        player.attack(pig);
        boolean hurt = pig.getHealth() < pig.getMaxHealth();
        item.discard();
        pig.discard();
        scene.check(pickedUp, "The player should pick up the diamond across the edge");
        scene.check(inReach && hurt, "The player should be able to hit the pig (in reach: " + inReach + ", hurt: " + hurt + ")");
    }

    private static void pet(Scene scene, ServerPlayer player) {
        Edge edge = scene.edge();
        Wolf wolf = edge.spawn(EntityType.WOLF, -8);
        wolf.setTame(true, false);
        wolf.setOwnerUUID(player.getUUID());
        player.setPos(edge.at(2));
        boolean near = wolf.shouldTryTeleportToOwner();
        player.setPos(edge.at(6));
        boolean far = wolf.shouldTryTeleportToOwner();
        for (int i = 0; i < 100 && wolf.distanceTo(player) > 6; i++) {
            wolf.tryToTeleportToOwner();
        }
        double distance = wolf.distanceTo(player);
        wolf.discard();
        scene.check(!near, "A wolf 10 blocks from its owner should walk, not teleport");
        scene.check(far, "A wolf 14 blocks from its owner should want to teleport");
        scene.check(distance <= 6, "The wolf should have teleported next to its owner, but is " + distance + " away");
    }

    private static void tempt(Scene scene, ServerPlayer player) {
        Edge edge = scene.edge();
        player.setPos(edge.at(4));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CARROT));
        Mob pig = edge.spawn(EntityType.PIG, -4);
        pig.setOnGround(true);
        GoalSelector goals = (GoalSelector) MobGameTests.field(Mob.class, "goalSelector", pig);
        boolean follows = false;
        for (int i = 0; i < 200 && !follows; i++) {
            goals.tick();
            var path = pig.getNavigation().getPath();
            follows = path != null && path.getTarget().getX() > pig.getX() + 6;
        }
        pig.discard();
        scene.check(follows, "The pig should walk east, across the edge, to the carrot");
    }

    private static void villagerPlaces(Scene scene) {
        Edge edge = scene.edge();
        BlockPos head = BlockPos.containing(edge.at(0.5));
        edge.level.setBlockAndUpdate(head, Blocks.RED_BED.defaultBlockState().setValue(BedBlock.PART, BedPart.HEAD));
        Villager villager = edge.spawn(EntityType.VILLAGER, -0.6);
        villager.setNoAi(true);
        villager.getBrain().setMemory(MemoryModuleType.HOME, GlobalPos.of(edge.level.dimension(), head));
        long time = edge.level.getGameTime();
        StrollToPoi.create(MemoryModuleType.HOME, 0.5F, 1, 10).tryStart(edge.level, villager, time);
        boolean strolls = villager.getBrain().getMemory(MemoryModuleType.WALK_TARGET).isPresent();
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        boolean sleeps = new SleepInBed().tryStart(edge.level, villager, time);
        villager.stopSleeping();
        villager.setPos(edge.at(-8));
        SetWalkTargetFromBlockMemory.create(MemoryModuleType.HOME, 0.5F, 1, 150, 1200).tryStart(edge.level, villager, time);
        BlockPos target = villager.getBrain().getMemory(MemoryModuleType.WALK_TARGET).map(walk -> walk.getTarget().currentBlockPosition()).orElse(null);
        villager.discard();
        edge.level.removeBlock(head, false);
        scene.check(strolls, "A villager next to its bed should know it's close enough to stroll there");
        scene.check(sleeps, "A villager next to its bed should be able to get in");
        scene.check(head.equals(target), "A villager 8 blocks away should walk straight to its bed at " + head + ", but heads for " + target);
    }

    private static TestFunction villagerSleeps(String name, int along) {
        return new TestFunction("wrap_sleep", name, WrapGameTests.STRUCTURE, 600, 0L, true, helper -> {
            Edge edge = new Edge(helper, 1, 0, along);
            BlockPos head = BlockPos.containing(edge.at(4.5));
            var bed = Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.EAST);
            edge.level.setBlockAndUpdate(head.west(), bed.setValue(BedBlock.PART, BedPart.FOOT));
            edge.level.setBlockAndUpdate(head, bed.setValue(BedBlock.PART, BedPart.HEAD));
            Villager villager = edge.spawn(EntityType.VILLAGER, -5);
            villager.getBrain().setMemory(MemoryModuleType.HOME, GlobalPos.of(edge.level.dimension(), head));
            helper.succeedWhen(() -> {
                villager.getBrain().setActiveActivityIfPossible(Activity.REST); // bedtime, whatever the clock says
                helper.assertTrue(villager.isSleeping(), "The villager should be in bed at " + head + ", but is at " + villager.position());
                villager.stopSleeping();
                villager.discard();
            });
        });
    }
}
