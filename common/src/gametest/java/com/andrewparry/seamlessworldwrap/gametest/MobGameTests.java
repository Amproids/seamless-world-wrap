package com.andrewparry.seamlessworldwrap.gametest;

import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import com.andrewparry.seamlessworldwrap.WrapSettings;
import com.mojang.authlib.GameProfile;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.UUID;

/** Mobs seeing, chasing and hitting each other across an edge. Each test has its own strip of floor in the air. */
final class MobGameTests {

    private static final int FLOOR = 100;

    private MobGameTests() {
    }

    /** A husk hunts a villager that can't move, 10 blocks away with the edge between them. */
    static TestFunction chase(String name, int dirX, int dirZ, int along) {
        return chase(name, EntityType.HUSK, dirX, dirZ, along);
    }

    static TestFunction chase(String name, EntityType<? extends Mob> hunterType, int dirX, int dirZ, int along) {
        return new TestFunction("wrap_mobs", name, WrapGameTests.STRUCTURE, 600, 0L, true, helper -> {
            Edge edge = new Edge(helper, dirX, dirZ, along);
            Mob villager = edge.spawn(EntityType.VILLAGER, 5);
            villager.setNoAi(true);
            Mob husk = edge.spawn(hunterType, -5);
            helper.succeedWhen(() -> {
                helper.assertTrue(villager.getHealth() < villager.getMaxHealth(),
                        "The villager wasn't hit; husk at " + husk.position() + ", target " + husk.getTarget());
                helper.assertTrue(husk.getTarget() == villager, "The husk should be after the villager");
                husk.discard();
                villager.discard();
            });
        });
    }

    /** Told once to walk somewhere, a mob gets there without needing a new path after crossing. */
    static TestFunction walk(String name, int along) {
        return new TestFunction("wrap_mobs", name, WrapGameTests.STRUCTURE, 600, 0L, true, helper -> {
            Edge edge = new Edge(helper, 1, 0, along);
            Mob pig = edge.spawn(EntityType.PIG, -5);
            pig.removeAllGoals(any -> true);
            Vec3 goal = edge.at(5);
            boolean[] sent = {false};
            helper.succeedWhen(() -> {
                if (!sent[0] && pig.onGround()) {
                    sent[0] = pig.getNavigation().moveTo(goal.x, goal.y, goal.z, 1.0);
                }
                helper.assertTrue(pig.position().distanceTo(goal) < 1.5, "Pig at " + pig.position() + ", should reach " + goal);
                pig.discard();
            });
        });
    }

    /** Placed past the edge (a spawn egg used from the near side), a mob still ticks and is moved into the world. */
    static TestFunction spawnedPastEdge(String name, int along) {
        return new TestFunction("wrap_mobs", name, WrapGameTests.STRUCTURE, 200, 0L, true, helper -> {
            Edge edge = new Edge(helper, 1, 0, along);
            Mob pig = EntityType.PIG.create(edge.level);
            Vec3 inside = edge.at(2);
            pig.setPos(inside.x + edge.wrap.width(), inside.y, inside.z);
            pig.removeAllGoals(any -> true);
            pig.setPersistenceRequired();
            edge.level.addFreshEntity(pig);
            helper.succeedWhen(() -> {
                helper.assertTrue(pig.tickCount > 5, "The pig is frozen at " + pig.position());
                helper.assertTrue(pig.position().distanceTo(inside) < 1, "The pig is at " + pig.position() + ", should be at " + inside);
                pig.discard();
            });
        });
    }

    static void distance(GameTestHelper helper) {
        Edge edge = new Edge(helper, 1, 1, 40);
        Mob a = edge.spawn(EntityType.PIG, -3);
        Mob b = edge.spawn(EntityType.PIG, 3);
        double expected = Math.sqrt(72);
        near(helper, "distanceTo", expected, a.distanceTo(b));
        near(helper, "distanceToSqr(entity)", 72, a.distanceToSqr(b));
        near(helper, "distanceToSqr(x, y, z)", 72, b.distanceToSqr(a.getX(), a.getY(), a.getZ()));
        discard(a, b);
    }

    static void sight(GameTestHelper helper) {
        Edge edge = new Edge(helper, 1, 0, 220);
        Mob a = edge.spawn(EntityType.PIG, -4);
        Mob b = edge.spawn(EntityType.PIG, 4);
        helper.assertTrue(a.hasLineOfSight(b) && b.hasLineOfSight(a), "They should see each other across the edge");
        BlockPos wall = BlockPos.containing(edge.at(1));
        for (int y = 0; y < 3; y++) {
            for (int side = -1; side <= 1; side++) {
                edge.level.setBlockAndUpdate(wall.offset(0, y, side), Blocks.STONE.defaultBlockState());
            }
        }
        helper.assertTrue(!a.hasLineOfSight(b) && !b.hasLineOfSight(a), "A wall past the edge should block the view");
        discard(a, b);
    }

    static void targetSearch(GameTestHelper helper) {
        Edge edge = new Edge(helper, 1, 0, 260);
        Mob a = edge.spawn(EntityType.HUSK, -4);
        Mob b = edge.spawn(EntityType.VILLAGER, 4);
        helper.assertTrue(TargetingConditions.forCombat().range(10).test(a, b), "8 blocks away is within a range of 10");
        helper.assertTrue(!TargetingConditions.forCombat().range(7).test(a, b), "8 blocks away is not within a range of 7");
        discard(a, b);
    }

    static TestFunction rangedAim(String name, EntityType<? extends Mob> type, int along) {
        return new TestFunction("wrap_mobs", name, WrapGameTests.STRUCTURE, 200, 0L, true, helper -> {
            Edge edge = new Edge(helper, 1, 0, along);
            Mob shooter = edge.spawn(type, -5);
            shooter.setNoAi(true);
            shooter.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
            Mob target = edge.spawn(EntityType.PIG, 5);
            target.setNoAi(true);
            Vec3[] shot = {null};
            helper.succeedWhen(() -> {
                if (shot[0] == null) {
                    helper.assertTrue(edge.level.getEntity(shooter.getUUID()) != null, "The chunk isn't active yet");
                    ((RangedAttackMob) shooter).performRangedAttack(target, 1);
                    Projectile projectile = edge.level.getEntitiesOfClass(Projectile.class, shooter.getBoundingBox().inflate(3)).getFirst();
                    shot[0] = projectile.getDeltaMovement();
                    discard(shooter, target, projectile);
                }
                helper.assertTrue(shot[0].x > 0.5 && Math.abs(shot[0].y) < 0.8, "The shot should go east, nearly level, but goes " + shot[0]);
            });
        });
    }

    /** Our changes to an entity are applied when its class first loads; load them all so a broken one shows up here. */
    static void everyEntityLoads(GameTestHelper helper) {
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            Entity entity = type.create(helper.getLevel());
            if (entity != null) {
                entity.discard();
            }
        }
    }

    static void knockback(GameTestHelper helper) {
        Edge edge = new Edge(helper, 1, 0, 340);
        Mob husk = edge.spawn(EntityType.HUSK, -0.6);
        Mob pig = edge.spawn(EntityType.PIG, 0.6);
        helper.assertTrue(husk.isWithinMeleeAttackRange(pig), "The pig should be within reach");
        pig.hurt(edge.level.damageSources().mobAttack(husk), 1);
        helper.assertTrue(pig.getDeltaMovement().x > 0, "The pig should be knocked east, but goes " + pig.getDeltaMovement());
        discard(husk, pig);
    }

    /** A blast 3 blocks away does the same with the edge in between as without it. */
    static TestFunction explosion(String name, int along) {
        return new TestFunction("wrap_mobs", name, WrapGameTests.STRUCTURE, 200, 0L, true, helper -> {
            Edge edge = new Edge(helper, 1, 0, along);
            Mob across = edge.spawn(EntityType.PIG, 1.5);
            Mob control = edge.spawn(EntityType.PIG, -5.5);
            across.setNoAi(true);
            control.setNoAi(true);
            Vec3[] push = {null, null};
            float[] health = {0, 0};
            helper.succeedWhen(() -> {
                if (push[1] == null) {
                    helper.assertTrue(edge.level.getEntity(across.getUUID()) != null && edge.level.getEntity(control.getUUID()) != null,
                            "The chunks aren't active yet");
                    push[0] = blast(edge, control, -8.5);
                    health[0] = control.getHealth();
                    control.discard();
                    push[1] = blast(edge, across, -1.5);
                    health[1] = across.getHealth();
                    across.discard();
                }
                helper.assertTrue(health[0] < control.getMaxHealth() && push[0].x > 0, "The blast without an edge should hurt and push east");
                near(helper, "health after the blast", health[0], health[1]);
                near(helper, "push east", push[0].x, push[1].x);
                near(helper, "push up", push[0].y, push[1].y);
            });
        });
    }

    private static Vec3 blast(Edge edge, Mob target, double from) {
        target.setHealth(target.getMaxHealth());
        target.setDeltaMovement(Vec3.ZERO);
        Vec3 pos = edge.at(from);
        edge.level.explode(null, pos.x, pos.y, pos.z, 2, Level.ExplosionInteraction.NONE);
        return target.getDeltaMovement();
    }

    static void endermanStare(GameTestHelper helper) {
        Edge edge = new Edge(helper, 1, 0, -100);
        EnderMan enderman = edge.spawn(EntityType.ENDERMAN, 4);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Vec3 stand = edge.at(-4);
        player.setPos(stand);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(stand.x + 8, enderman.getEyeY(), stand.z));
        helper.assertTrue(endermanCall(enderman, "isLookingAtMe", Player.class, player), "Looking east across the edge is a stare");
        player.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(stand.x - 8, enderman.getEyeY(), stand.z));
        helper.assertTrue(!endermanCall(enderman, "isLookingAtMe", Player.class, player), "Looking west, away from it, is not a stare");
        discard(enderman);
    }

    static void endermanTeleport(GameTestHelper helper) {
        Edge edge = new Edge(helper, 1, 0, -60);
        EnderMan enderman = edge.spawn(EntityType.ENDERMAN, -8);
        Mob target = edge.spawn(EntityType.PIG, 8);
        // The spot is partly random and can be blocked, so it gets a few tries, as in the game.
        boolean moved = false;
        for (int i = 0; i < 50 && !moved; i++) {
            moved = endermanCall(enderman, "teleportTowards", Entity.class, target);
        }
        double x = enderman.getX();
        double past = SeamWrap.deltaX(edge.wrap, edge.at(0).x, x);
        discard(enderman, target);
        helper.assertTrue(moved, "The enderman never teleported");
        helper.assertTrue(past > 0, "The enderman should land across the edge, but is " + past + " blocks past it");
    }

    /** These methods are only visible inside the game's own package. */
    private static boolean endermanCall(EnderMan enderman, String name, Class<?> type, Entity argument) {
        try {
            Method method = EnderMan.class.getDeclaredMethod(name, type);
            method.setAccessible(true);
            return (boolean) method.invoke(enderman, argument);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static void phantomNotices(GameTestHelper helper) {
        Edge edge = new Edge(helper, 1, 0, -380);
        Mob phantom = edge.spawn(EntityType.PHANTOM, -5);
        ServerPlayer player = new ServerPlayer(edge.level.getServer(), edge.level,
                new GameProfile(UUID.randomUUID(), "wrap-test"), ClientInformation.createDefault());
        player.setPos(edge.at(5));
        edge.level.players().add(player);
        try {
            GoalSelector targets = (GoalSelector) field(Mob.class, "targetSelector", phantom);
            for (int i = 0; i < 100 && phantom.getTarget() == null; i++) {
                targets.tick();
            }
            helper.assertTrue(phantom.getTarget() == player, "The phantom should notice the player across the edge");
        } finally {
            edge.level.players().remove(player);
            discard(phantom);
        }
    }

    static TestFunction phantomDives(String name, int along) {
        return new TestFunction("wrap_mobs", name, WrapGameTests.STRUCTURE, 600, 0L, true, helper -> {
            Edge edge = new Edge(helper, 1, 0, along);
            Mob pig = edge.spawn(EntityType.PIG, 5);
            pig.setNoAi(true);
            Mob phantom = edge.spawn(EntityType.PHANTOM, -8);
            phantom.setPos(phantom.position().add(0, 6, 0));
            // Daylight would burn it, and being hurt breaks off a dive.
            phantom.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 10000));
            phantom.setTarget(pig);
            helper.succeedWhen(() -> {
                helper.assertTrue(pig.getHealth() < pig.getMaxHealth(), "The pig wasn't hit; phantom at " + phantom.position());
                discard(pig, phantom);
            });
        });
    }

    static Object field(Class<?> owner, String name, Object from) {
        try {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            return field.get(from);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static void lead(GameTestHelper helper) {
        Edge edge = new Edge(helper, 1, 0, 380);
        Pig pig = (Pig) edge.spawn(EntityType.PIG, -4);
        Mob holder = edge.spawn(EntityType.PIG, 4);
        pig.setDeltaMovement(Vec3.ZERO);
        pig.elasticRangeLeashBehaviour(holder, pig.distanceTo(holder));
        near(helper, "pull", 0.4, pig.getDeltaMovement().x);
        Boat boat = EntityType.BOAT.create(edge.level);
        boat.setPos(pig.position());
        boat.elasticRangeLeashBehaviour(holder, boat.distanceTo(holder));
        helper.assertTrue(boat.getDeltaMovement().x > 0, "The boat should be pulled east, but goes " + boat.getDeltaMovement());
        discard(pig, holder, boat);
    }

    /** The game remembers block walkability; a block placed past the edge has to show up. */
    static void walkableBlocks(GameTestHelper helper) {
        Edge edge = new Edge(helper, 1, 0, 420);
        Mob pig = edge.spawn(EntityType.PIG, -2);
        int x = edge.wrap.minX() + edge.wrap.width() + 1;
        BlockPos pastEdge = new BlockPos(x, FLOOR + 1, 420);
        WrapGameTests.checkEquals(helper, "empty block", PathType.OPEN,
                new PathfindingContext(edge.level, pig).getPathTypeFromState(x, FLOOR + 1, 420));
        edge.level.setBlockAndUpdate(pastEdge, Blocks.STONE.defaultBlockState());
        WrapGameTests.checkEquals(helper, "same block with stone in it", PathType.BLOCKED,
                new PathfindingContext(edge.level, pig).getPathTypeFromState(x, FLOOR + 1, 420));
        discard(pig);
    }

    private static void near(GameTestHelper helper, String what, double expected, double actual) {
        helper.assertTrue(Math.abs(expected - actual) < 0.01, what + ": expected " + expected + ", got " + actual);
    }

    private static void discard(Entity... entities) {
        for (Entity entity : entities) {
            entity.discard();
        }
    }

    /** A floor across an edge. Positions are given in blocks past the edge; negative is before it. */
    static final class Edge {
        final ServerLevel level;
        final WrapSettings wrap;
        private final int dirX;
        private final int dirZ;
        private final int along;

        Edge(GameTestHelper helper, int dirX, int dirZ, int along) {
            this.level = helper.getLevel().getServer().overworld();
            this.wrap = SeamWrap.of(level);
            this.dirX = dirX;
            this.dirZ = dirZ;
            this.along = along;
            for (int far = -9; far <= 9; far++) {
                Vec3 center = at(far);
                BlockPos pos = SeamWrap.canonical(wrap, BlockPos.containing(center));
                for (int side = 0; side < 4; side++) {
                    // All four corners of this bit of floor: at a world corner they are in different chunks,
                    // and mobs freeze in a chunk that isn't active.
                    BlockPos corner = SeamWrap.canonical(wrap, pos.offset((side & 1) * 6 - 3, 0, (side & 2) * 3 - 3));
                    level.setChunkForced(corner.getX() >> 4, corner.getZ() >> 4, true);
                }
                for (int dx = -3; dx <= 3; dx++) {
                    for (int dz = -3; dz <= 3; dz++) {
                        level.setBlockAndUpdate(pos.offset(dx, -1, dz), Blocks.STONE.defaultBlockState());
                    }
                }
            }
        }

        Vec3 at(double past) {
            double x = dirX == 0 ? along + 0.5 : wrap.minX() + wrap.width() + past;
            double z = dirZ == 0 ? along + 0.5 : wrap.minZ() + wrap.height() + past;
            return new Vec3(wrap.wrapX(x), FLOOR + 1, wrap.wrapZ(z));
        }

        <T extends Mob> T spawn(EntityType<T> type, double past) {
            T mob = type.create(level);
            Vec3 pos = at(past);
            mob.moveTo(pos.x, pos.y, pos.z, 0, 0);
            mob.setPersistenceRequired();
            level.addFreshEntity(mob);
            return mob;
        }
    }
}
