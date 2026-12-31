package com.andrewparry.seamlessworldwrap.gametest;

import com.andrewparry.seamlessworldwrap.gametest.MobGameTests.Edge;
import com.andrewparry.seamlessworldwrap.wrap.SeamWrap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/** Everything else that looks for, pushes, shoots at or follows an entity across an edge. */
final class EntityGameTests {

    private EntityGameTests() {
    }

    static List<TestFunction> all() {
        return List.of(
                when("search_across_edge", 20, EntityGameTests::search),
                when("entities_push_apart_across_edge", 60, EntityGameTests::push),
                when("stand_on_boat_across_edge", -20, EntityGameTests::standOnBoat),
                when("potion_cloud_across_edge", -420, EntityGameTests::potionCloud),
                when("eye_of_ender_flies_across_edge", -460, EntityGameTests::eyeOfEnder),
                when("loyalty_trident_returns_across_edge", 440, EntityGameTests::trident),
                shoots("blaze_shoots_across_edge", EntityType.BLAZE, 480, 0),
                shoots("ghast_shoots_across_edge", EntityType.GHAST, 80, 3),
                shoots("wither_shoots_across_edge", EntityType.WITHER, 120, 0),
                shoots("llama_spits_across_edge", EntityType.LLAMA, 160, 0),
                shoots("pillager_shoots_across_edge", EntityType.PILLAGER, 200, 0),
                shoots("evoker_fangs_across_edge", EntityType.EVOKER, 240, 0),
                breeze("breeze_hits_across_edge", 280),
                bullet("shulker_bullet_across_edge", 320),
                MobGameTests.chase("zoglin_chases_across_edge", EntityType.ZOGLIN, 1, 0, 360),
                rides("boat_carries_rider_across_edge", EntityType.BOAT, Blocks.BLUE_ICE, Blocks.AIR, 470),
                rides("minecart_carries_rider_across_edge", EntityType.MINECART, Blocks.STONE, Blocks.RAIL, 430),
                follows("baby_follows_parent_across_edge", 400),
                breeds("animals_breed_across_edge", -40),
                when("flee_and_approach_across_edge", -80, EntityGameTests::fleeAndApproach));
    }

    /** Runs {@code body} once the strip's chunks are active, so searches can find what it spawns. */
    static TestFunction when(String name, int along, Consumer<Scene> body) {
        return new TestFunction("wrap_entities", name, WrapGameTests.STRUCTURE, 200, 0L, true, helper -> {
            Edge edge = new Edge(helper, 1, 0, along);
            Mob west = still(edge, EntityType.PIG, -8);
            Mob east = still(edge, EntityType.PIG, 8);
            List<String> problems = new ArrayList<>();
            boolean[] done = {false};
            helper.succeedWhen(() -> {
                if (!done[0]) {
                    helper.assertTrue(active(edge, west) && active(edge, east), "The chunks aren't active yet");
                    west.discard();
                    east.discard();
                    done[0] = true;
                    body.accept(new Scene(helper, edge, problems));
                }
                // This block runs again after a failure, but the scene only once, so its problems are kept.
                helper.assertTrue(problems.isEmpty(), String.join("; ", problems));
            });
        });
    }

    record Scene(GameTestHelper helper, Edge edge, List<String> problems) {
        void check(boolean ok, String message) {
            if (!ok) {
                problems.add(message);
            }
        }
    }

    private static void search(Scene scene) {
        Edge edge = scene.edge;
        Mob a = still(edge, EntityType.PIG, -1);
        Mob b = still(edge, EntityType.PIG, 1);
        List<Pig> nearA = edge.level.getEntitiesOfClass(Pig.class, a.getBoundingBox().inflate(3));
        List<Entity> nearB = edge.level.getEntities(b, b.getBoundingBox().inflate(3));
        List<Pig> close = edge.level.getEntitiesOfClass(Pig.class, a.getBoundingBox().inflate(0.5));
        AABB whole = new AABB(edge.wrap.minX() - 40, 90, 10, edge.wrap.minX() + edge.wrap.width() + 40, 110, 30);
        List<Pig> everywhere = edge.level.getEntitiesOfClass(Pig.class, whole);
        a.discard();
        b.discard();
        scene.check(nearA.size() == 2 && nearA.contains(b), "Searching around the west pig should find both, but finds " + nearA);
        scene.check(nearB.equals(List.of(a)), "Searching around the east pig should find the west one, but finds " + nearB);
        scene.check(close.equals(List.of(a)), "A small box should only find the pig in it, but finds " + close);
        scene.check(everywhere.size() == 2, "A box bigger than the world should find each pig once, but finds " + everywhere);
    }

    private static void push(Scene scene) {
        Edge edge = scene.edge;
        Mob a = still(edge, EntityType.PIG, -0.3);
        Mob b = still(edge, EntityType.PIG, 0.3);
        a.setDeltaMovement(Vec3.ZERO);
        b.setDeltaMovement(Vec3.ZERO);
        a.push(b);
        a.discard();
        b.discard();
        scene.check(a.getDeltaMovement().x < 0 && b.getDeltaMovement().x > 0,
                "They should be pushed apart, but go " + a.getDeltaMovement() + " and " + b.getDeltaMovement());
        var cart = EntityType.MINECART.create(edge.level);
        cart.setPos(edge.at(-0.4));
        Mob c = still(edge, EntityType.PIG, 0.4);
        c.setDeltaMovement(Vec3.ZERO);
        cart.push(c);
        c.discard();
        cart.discard();
        scene.check(cart.getDeltaMovement().x < 0 && c.getDeltaMovement().x > 0,
                "The minecart should be pushed west and the pig east, but they go " + cart.getDeltaMovement() + " and " + c.getDeltaMovement());
    }

    private static void standOnBoat(Scene scene) {
        Edge edge = scene.edge;
        Boat boat = EntityType.BOAT.create(edge.level);
        boat.setPos(edge.at(0.5));
        edge.level.addFreshEntity(boat);
        Mob pig = still(edge, EntityType.PIG, -0.4);
        double top = boat.getBoundingBox().maxY;
        pig.setPos(pig.getX(), top + 0.1, pig.getZ());
        pig.move(MoverType.SELF, new Vec3(0, -0.4, 0));
        double feet = pig.getY();
        boat.discard();
        pig.discard();
        scene.check(Math.abs(feet - top) < 0.01, "The pig should land on the boat at " + top + ", but its feet are at " + feet);
    }

    private static void potionCloud(Scene scene) {
        Edge edge = scene.edge;
        Mob pig = still(edge, EntityType.PIG, 1);
        Vec3 pos = edge.at(-1);
        AreaEffectCloud cloud = new AreaEffectCloud(edge.level, pos.x, pos.y, pos.z);
        cloud.setRadius(3);
        cloud.setWaitTime(0);
        cloud.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200));
        for (int i = 0; i < 10; i++) {
            cloud.tickCount++;
            cloud.tick();
        }
        boolean affected = pig.hasEffect(MobEffects.GLOWING);
        cloud.discard();
        pig.discard();
        scene.check(affected, "The cloud should affect the pig across the edge");
    }

    private static void eyeOfEnder(Scene scene) {
        Edge edge = scene.edge;
        Vec3 pos = edge.at(-3);
        EyeOfEnder eye = new EyeOfEnder(edge.level, pos.x, pos.y, pos.z);
        eye.signalTo(BlockPos.containing(edge.at(100)));
        for (int i = 0; i < 5; i++) {
            eye.tick();
        }
        double x = eye.getX();
        eye.discard();
        scene.check(x > pos.x, "The eye should fly east, but went from " + pos.x + " to " + x);
    }

    private static void trident(Scene scene) {
        Edge edge = scene.edge;
        Mob owner = still(edge, EntityType.PIG, 5);
        ItemStack stack = new ItemStack(Items.TRIDENT);
        stack.enchant(edge.level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.LOYALTY), 3);
        ThrownTrident trident = new ThrownTrident(edge.level, owner, stack);
        trident.setPos(edge.at(-5).add(0, 1, 0));
        trident.setDeltaMovement(Vec3.ZERO);
        trident.setNoPhysics(true);
        trident.tick();
        Vec3 way = trident.getDeltaMovement();
        owner.discard();
        trident.discard();
        scene.check(way.x > 0, "The trident should fly east, back to its owner, but goes " + way);
    }

    /** With its own AI, the mob attacks a target across the edge. Its first shot has to go that way. */
    private static TestFunction shoots(String name, EntityType<? extends Mob> type, int along, int up) {
        // The wither attacks everything and breaks blocks, so it runs alone.
        return new TestFunction(type == EntityType.WITHER ? "wrap_wither" : "wrap_shooters", name, WrapGameTests.STRUCTURE, 500, 0L, true, helper -> {
            Edge edge = new Edge(helper, 1, 0, along);
            Mob target = still(edge, EntityType.PIG, 5);
            Mob shooter = edge.spawn(type, -5);
            shooter.setPos(shooter.position().add(0, up, 0));
            shooter.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 10000));
            if (type == EntityType.PILLAGER) {
                shooter.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW));
            }
            target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
            target.setHealth(1000);
            Vec3 post = shooter.position();
            Double[] way = {null};
            String[] what = {null};
            helper.succeedWhen(() -> {
                if (way[0] == null) {
                    // Ghasts and withers drift about, sometimes so close that a shot hits before it is seen here.
                    if (type == EntityType.GHAST || type == EntityType.WITHER) {
                        shooter.setPos(post);
                    }
                    shooter.setTarget(target);
                    for (Entity shot : edge.level.getEntities(shooter, shooter.getBoundingBox().inflate(6))) {
                        if (way[0] == null && shot instanceof Projectile projectile && projectile.getOwner() == shooter && !randomShot(shot)) {
                            way[0] = aim(edge, shot.getDeltaMovement(), shot, target);
                            what[0] = shot.toString();
                        } else if (way[0] == null && shot.getType() == EntityType.EVOKER_FANGS) {
                            way[0] = aim(edge, SeamWrap.shortWay(edge.level, shot.position().subtract(shooter.position())), shooter, target);
                            what[0] = shot.toString();
                        }
                    }
                    helper.assertTrue(way[0] != null, shooter + " hasn't attacked " + target);
                    target.discard();
                    shooter.discard();
                    edge.level.getEntities(shooter, new AABB(BlockPos.containing(edge.at(0))).inflate(12),
                            e -> e instanceof Projectile || e.getType() == EntityType.EVOKER_FANGS).forEach(Entity::discard);
                }
                helper.assertTrue(way[0] > 0.5, what[0] + " should go toward the target (1), but its aim is " + way[0]);
            });
        });
    }

    /** 1 if {@code way} points straight at the target's nearest copy, -1 if straight away from it. */
    private static double aim(Edge edge, Vec3 way, Entity from, Entity target) {
        Vec3 there = SeamWrap.shortWay(edge.level, target.getBoundingBox().getCenter().subtract(from.position()));
        return way.normalize().dot(there.normalize());
    }

    /** The wither's side heads shoot blue skulls at random places when they have no target. */
    private static boolean randomShot(Entity shot) {
        return shot instanceof WitherSkull skull && skull.isDangerous();
    }

    private static TestFunction breeze(String name, int along) {
        return hurtsTarget(name, along, edge -> edge.spawn(EntityType.BREEZE, -5), EntityType.IRON_GOLEM);
    }

    private static TestFunction bullet(String name, int along) {
        return hurtsTarget(name, along, edge -> still(edge, EntityType.SHULKER, -5), EntityType.PIG);
    }

    private static TestFunction hurtsTarget(String name, int along, Function<Edge, Mob> spawnShooter, EntityType<? extends Mob> targetType) {
        return new TestFunction("wrap_shooters", name, WrapGameTests.STRUCTURE, 600, 0L, true, helper -> {
            Edge edge = new Edge(helper, 1, 0, along);
            Mob target = still(edge, targetType, 4);
            Mob shooter = spawnShooter.apply(edge);
            int[] ticks = {0};
            helper.succeedWhen(() -> {
                helper.assertTrue(active(edge, shooter) && active(edge, target), "The chunks aren't active yet");
                // Bullets steer partly at random and can hit the floor, so one isn't enough.
                if (ticks[0]++ % 60 == 0 && shooter.getType() == EntityType.SHULKER) {
                    edge.level.addFreshEntity(new ShulkerBullet(edge.level, shooter, target, Direction.Axis.Y));
                }
                helper.assertTrue(target.getHealth() < target.getMaxHealth(), target + " wasn't hit by " + shooter);
                target.discard();
                shooter.discard();
            });
        });
    }

    /** Pushed once, it has to cross the edge with its rider and keep going. */
    private static TestFunction rides(String name, EntityType<?> type, Block ground, Block track, int along) {
        return new TestFunction("wrap_rides", name, WrapGameTests.STRUCTURE, 300, 0L, true, helper -> {
            Edge edge = new Edge(helper, 1, 0, along);
            for (double past = -9.5; past <= 9.5; past++) {
                BlockPos pos = BlockPos.containing(edge.at(past));
                for (int side = -1; side <= 1; side++) { // a boat is wider than a block
                    edge.level.setBlockAndUpdate(pos.offset(0, -1, side), ground.defaultBlockState());
                }
                edge.level.setBlockAndUpdate(pos, track == Blocks.RAIL
                        ? track.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.EAST_WEST) : track.defaultBlockState());
            }
            Entity vehicle = type.create(edge.level);
            vehicle.moveTo(edge.at(-5).x, edge.at(-5).y, edge.at(-5).z, -90, 0);
            edge.level.addFreshEntity(vehicle);
            Mob rider = still(edge, EntityType.PIG, -5);
            rider.startRiding(vehicle, true);
            boolean[] pushed = {false};
            helper.succeedWhen(() -> {
                helper.assertTrue(active(edge, vehicle) && active(edge, rider), "The chunks aren't active yet");
                if (!pushed[0]) {
                    vehicle.setDeltaMovement(0.4, 0, 0);
                    pushed[0] = true;
                }
                // The far side has negative coordinates.
                helper.assertTrue(vehicle.getX() < 0 && vehicle.getX() > edge.at(2).x, "It's at " + vehicle.position() + ", moving " + vehicle.getDeltaMovement());
                helper.assertTrue(rider.getVehicle() == vehicle && rider.distanceTo(vehicle) < 2, "The rider was left at " + rider.position());
                helper.assertTrue(vehicle.getDeltaMovement().x > 0.05, "It should keep its speed, but moves " + vehicle.getDeltaMovement());
                rider.discard();
                vehicle.discard();
            });
        });
    }

    private static TestFunction follows(String name, int along) {
        return new TestFunction("wrap_entities", name, WrapGameTests.STRUCTURE, 500, 0L, true, helper -> {
            Edge edge = new Edge(helper, 1, 0, along);
            Mob parent = still(edge, EntityType.PIG, 3.5);
            Pig baby = edge.spawn(EntityType.PIG, -3.5);
            baby.setAge(-20000);
            helper.succeedWhen(() -> {
                helper.assertTrue(baby.distanceTo(parent) < 4, "The baby is still at " + baby.position());
                baby.discard();
                parent.discard();
            });
        });
    }

    private static TestFunction breeds(String name, int along) {
        return new TestFunction("wrap_entities", name, WrapGameTests.STRUCTURE, 500, 0L, true, helper -> {
            Edge edge = new Edge(helper, 1, 0, along);
            Animal a = edge.spawn(EntityType.PIG, -2.5);
            Animal b = edge.spawn(EntityType.PIG, 2.5);
            a.setInLove(null);
            b.setInLove(null);
            helper.succeedWhen(() -> {
                List<Pig> pigs = edge.level.getEntitiesOfClass(Pig.class, new AABB(BlockPos.containing(edge.at(0))).inflate(10));
                helper.assertTrue(pigs.stream().anyMatch(AgeableMob::isBaby), "No baby; the parents are at " + a.position() + " and " + b.position());
                pigs.forEach(Entity::discard);
            });
        });
    }

    /** Fleeing, panicking and walking toward something all pick a spot this way. */
    private static void fleeAndApproach(Scene scene) {
        Edge edge = scene.edge;
        Pig pig = edge.spawn(EntityType.PIG, -1);
        pig.setOnGround(true);
        Vec3 other = edge.at(3);
        int away = 0;
        int toward = 0;
        for (int i = 0; i < 200; i++) {
            Vec3 flee = DefaultRandomPos.getPosAway(pig, 6, 2, other);
            Vec3 approach = LandRandomPos.getPosTowards(pig, 6, 2, other);
            if (flee != null) {
                away++;
                scene.check(flee.x <= pig.getX() + 1, "Fleeing should go west, but goes from " + pig.getX() + " to " + flee.x);
            }
            if (approach != null) {
                toward++;
                scene.check(approach.x >= pig.getX() - 1, "Approaching should go east, but goes from " + pig.getX() + " to " + approach.x);
            }
        }
        pig.discard();
        scene.check(away > 0 && toward > 0, "Found " + away + " spots away and " + toward + " spots toward");
    }

    private static boolean active(Edge edge, Entity entity) {
        return edge.level.getEntity(entity.getUUID()) != null && edge.level.isPositionEntityTicking(entity.blockPosition());
    }

    private static <T extends Mob> T still(Edge edge, EntityType<T> type, double past) {
        T mob = edge.spawn(type, past);
        mob.setNoAi(true);
        return mob;
    }
}
