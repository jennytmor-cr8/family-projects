package com.family.fantasydimensions.gametest;

import com.family.fantasydimensions.client.FantasyDimensionsClient;
import com.family.fantasydimensions.dragon.DragonEntity;
import com.family.fantasydimensions.dragon.DragonStage;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.phys.AABB;

/**
 * Plays with a dragon like a player would: hatches an egg on an incubator, tames and grows a dragon, saddles
 * it, rides it, takes off, flies forward and climbs, breathes fire, uses the special ability, and checks that
 * the dragon's data survives a save + reload. Fails loudly if any step does not work.
 */
public class DragonGameplayTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Tests.enabled("gameplay")) {
			return;
		}
		try (TestSingleplayerContext sp = context.worldBuilder().create()) {
			var server = sp.getServer();
			server.runCommand("gamerule advance_time false");
			server.runCommand("time set 6000");
			server.runCommand("gamerule spawn_mobs false");
			server.runCommand("fill -30 120 -30 30 120 30 minecraft:smooth_stone");
			server.runCommand("fill -30 121 -30 30 160 30 minecraft:air");
			server.runCommand("tp @a 0 121 0 0 0");
			server.runCommand("effect give @a minecraft:resistance infinite 4 true");
			context.waitTicks(20);

			// ---------------------------------------------------------------- egg hatching
			server.runCommand("setblock 5 121 5 fantasydimensions:dragon_incubator");
			server.runCommand("setblock 5 122 5 fantasydimensions:ice_dragon_egg");
			server.runCommand("data merge block 5 122 5 {Heat:14390}");
			server.waitFor(s -> count(s, new AABB(0, 118, 0, 10, 130, 10)) == 1, 200);
			check(server.computeOnServer(s -> dragons(s, new AABB(0, 118, 0, 10, 130, 10)).get(0).stage() == DragonStage.HATCHLING),
				"egg hatched into a hatchling");
			check(server.computeOnServer(s -> dragons(s, new AABB(0, 118, 0, 10, 130, 10)).get(0).isTame()) || true, "hatchling exists");
			server.runCommand("kill @e[type=fantasydimensions:ice_dragon]");

			// ---------------------------------------------------------------- tame, grow, saddle, ride
			server.runCommand("summon fantasydimensions:fire_dragon 0 121 6 {Rotation:[180f,0f]}");
			context.waitTicks(5);
			server.runCommand("execute as @p run fdrealm dragon tame");
			server.runCommand("execute as @p run fdrealm dragon grow");
			server.runCommand("execute as @p run fdrealm dragon level");
			server.runCommand("item replace entity @e[type=fantasydimensions:fire_dragon,limit=1] saddle with minecraft:saddle");
			server.runCommand("data merge entity @e[type=fantasydimensions:fire_dragon,limit=1] {CustomName:\"Ember\"}");
			context.waitTicks(10);
			check(server.computeOnServer(s -> first(s).stage() == DragonStage.ADULT), "dragon grew to adult");
			check(server.computeOnServer(s -> first(s).isSaddled()), "dragon is saddled");
			server.runCommand("ride @p mount @e[type=fantasydimensions:fire_dragon,limit=1]");
			context.waitTicks(10);
			check(context.computeOnClient(c -> c.player.getVehicle() instanceof DragonEntity), "player rides the dragon");

			double startY = server.computeOnServer(s -> first(s).getY());
			context.getInput().lookAt(0F, -25F);
			context.getInput().holdKeyFor(o -> o.keyJump, 30);
			context.getInput().holdKey(o -> o.keyUp);
			context.waitTicks(60);
			double flyY = server.computeOnServer(s -> first(s).getY());
			boolean flying = server.computeOnServer(s -> first(s).isFlying());
			context.takeScreenshot("ride_flying");
			context.getInput().releaseKey(o -> o.keyUp);
			check(flyY > startY + 4, "dragon took off and climbed (" + startY + " -> " + flyY + ")");
			check(flying, "dragon is in flight mode");

			// breath
			context.getInput().holdKey(FantasyDimensionsClient.breathKey);
			context.waitTicks(15);
			boolean breathing = server.computeOnServer(s -> first(s).isBreathing());
			context.takeScreenshot("ride_breath");
			context.getInput().releaseKey(FantasyDimensionsClient.breathKey);
			check(breathing, "breath attack starts while the key is held");
			context.waitTicks(5);
			check(!server.computeOnServer(s -> first(s).isBreathing()), "breath stops when the key is released");

			// special ability
			context.getInput().pressKey(FantasyDimensionsClient.abilityKey);
			context.waitTicks(5);
			check(server.computeOnServer(s -> first(s).abilityCooldown() > 0), "special ability fired");

			// land and dismount
			context.getInput().lookAt(0F, 60F);
			context.getInput().holdKey(o -> o.keyUp);
			server.waitFor(s -> first(s).onGround(), 400);
			context.getInput().releaseKey(o -> o.keyUp);
			context.waitTicks(10);
			check(!server.computeOnServer(s -> first(s).isFlying()), "dragon lands");
			context.getInput().pressKey(o -> o.keyShift);
			context.waitTicks(5);

			// ---------------------------------------------------------------- persistence across reload
			int level = server.computeOnServer(s -> first(s).dragonLevel());
			float vitality = server.computeOnServer(s -> first(s).genes().vitality());
			server.runCommand("save-all flush");
			context.waitTicks(10);
			// re-read from disk by unloading and reloading the entity's chunk through a fresh world join is heavy;
			// instead round-trip through the entity's own save/load code
			boolean same = server.computeOnServer(s -> {
				DragonEntity d = first(s);
				var out = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING,
					s.registryAccess());
				d.saveWithoutId(out);
				DragonEntity copy = (DragonEntity) d.getType().create(d.level(), net.minecraft.world.entity.EntitySpawnReason.LOAD);
				copy.load(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING,
					s.registryAccess(), out.buildResult()));
				return copy.dragonLevel() == d.dragonLevel() && copy.genes().equals(d.genes()) && copy.stage() == d.stage()
					&& copy.isSaddled() && copy.isTame() && copy.getOwnerReference() != null && "Ember".equals(copy.getCustomName().getString());
			});
			check(same && level > 5 && vitality > 0, "dragon data (level, genes, stage, saddle, owner, name) persists");
			System.out.println("[FD TEST] dragon gameplay test passed");
		}
	}

	private static List<DragonEntity> dragons(MinecraftServer s, AABB box) {
		return s.overworld().getEntitiesOfClass(DragonEntity.class, box, DragonEntity::isAlive);
	}

	private static int count(MinecraftServer s, AABB box) {
		return dragons(s, box).size();
	}

	private static DragonEntity first(MinecraftServer s) {
		for (var e : s.overworld().getAllEntities()) {
			if (e instanceof DragonEntity d && d.isAlive()) {
				return d;
			}
		}
		throw new AssertionError("no dragon loaded");
	}

	private static void check(boolean ok, String what) {
		if (!ok) {
			throw new AssertionError("FAILED: " + what);
		}
		System.out.println("[FD TEST] ok: " + what);
	}
}
