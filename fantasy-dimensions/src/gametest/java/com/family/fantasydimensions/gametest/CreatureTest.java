package com.family.fantasydimensions.gametest;

import com.family.fantasydimensions.boss.AncientDragonEntity;
import com.family.fantasydimensions.boss.GuardianBossEntity;
import com.family.fantasydimensions.creature.LumifawnEntity;
import com.family.fantasydimensions.creature.RealmMonster;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;

/**
 * Creatures and bosses in survival: shows every creature, hatches one from its spawn egg, checks that
 * monsters hunt the player and drop their loot, then summons each guardian at an Ancient Altar with a
 * sigil, checks the boss bar and phases, defeats it and checks its rewards.
 */
public class CreatureTest implements FabricClientGameTest {
	private static final AABB AREA = new AABB(-40, 100, -40, 40, 180, 40);

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Tests.enabled("creatures")) {
			return;
		}
		try (TestSingleplayerContext sp = context.worldBuilder().create()) {
			TestServerContext server = sp.getServer();
			server.runCommand("gamerule advance_time false");
			server.runCommand("time set 6000");
			server.runCommand("gamerule spawn_mobs false");
			server.runCommand("difficulty normal");
			server.runCommand("fill -40 120 -40 40 120 40 minecraft:grass_block");
			server.runCommand("fill -40 121 -40 40 170 40 minecraft:air");
			server.runCommand("gamemode survival @a");
			server.runCommand("tp @a 0 121 -6 0 0");
			server.runCommand("effect give @a minecraft:resistance infinite 4 true");
			server.runCommand("effect give @a minecraft:saturation infinite 1 true");
			server.runCommand("effect give @a minecraft:regeneration infinite 3 true");
			context.waitTicks(20);

			// ---------------------------------------------------------------- lineup of every creature
			String[] lineup = {"lumifawn", "frost_wolf", "ember_imp", "glimmer_moth", "shade_wraith", "crystal_golem", "ruin_sentinel"};
			for (int i = 0; i < lineup.length; i++) {
				server.runCommand("summon fantasydimensions:" + lineup[i] + " " + (-9 + i * 3) + " 121 4 {NoAI:1b,PersistenceRequired:1b,"
					+ "Rotation:[180f,0f],Tags:[\"show\"]}");
			}
			server.runCommand("summon fantasydimensions:sky_ray 0 125 8 {NoAI:1b,PersistenceRequired:1b,Rotation:[150f,0f],Tags:[\"show\"]}");
			context.waitTicks(10);
			context.getInput().lookAt(0F, -5F);
			context.waitTicks(10);
			context.takeScreenshot("creatures_lineup");
			check(server.computeOnServer(s -> s.overworld().getEntitiesOfClass(Entity.class, AREA, e -> e.entityTags().contains("show")).size()
				== lineup.length + 1), "all eight creatures exist");
			server.runCommand("kill @e[tag=show]");

			// ---------------------------------------------------------------- spawn egg in survival
			hold(server, "lumifawn_spawn_egg");
			context.getInput().lookAt(0F, 60F);
			use(context);
			check(server.computeOnServer(s -> !s.overworld().getEntitiesOfClass(LumifawnEntity.class, AREA, e -> true).isEmpty()),
				"a lumifawn spawn egg places a lumifawn");
			server.runCommand("kill @e[type=fantasydimensions:lumifawn]");
			server.runCommand("kill @e[type=item]");

			// ---------------------------------------------------------------- monsters hunt the player
			server.runCommand("summon fantasydimensions:frost_wolf 0 121 4 {PersistenceRequired:1b}");
			server.runCommand("summon fantasydimensions:ember_imp 6 121 6 {PersistenceRequired:1b}");
			server.waitFor(s -> s.overworld().getEntitiesOfClass(RealmMonster.class, AREA, m -> m.getTarget() != null).size() == 2, 200);
			check(true, "frost wolf and ember imp target the player");
			server.waitFor(s -> s.getPlayerList().getPlayers().get(0).getLastHurtByMob() != null, 300);
			check(true, "monsters land hits on the player");
			context.getInput().lookAt(0F, 10F);
			context.takeScreenshot("creatures_fight");
			server.runCommand("kill @e[type=fantasydimensions:frost_wolf]");
			server.runCommand("kill @e[type=fantasydimensions:ember_imp]");
			server.runCommand("kill @e[type=item]");

			// ---------------------------------------------------------------- loot
			server.runCommand("summon fantasydimensions:crystal_golem 0 121 3 {NoAI:1b,Tags:[\"loot\"]}");
			context.waitTicks(5);
			server.runCommand("damage @e[tag=loot,limit=1] 500 minecraft:player_attack by @p");
			context.waitTicks(30);
			check(hasItem(server, "fantasydimensions:purple_crystal_shard"), "crystal golem drops crystal shards");
			server.runCommand("kill @e[type=item]");

			// ---------------------------------------------------------------- bosses summoned at the altar
			server.runCommand("setblock 0 121 6 fantasydimensions:ancient_altar");
			String[][] bosses = {{"crystal_sigil", "crystal_colossus", "fantasydimensions:skyshatter"},
				{"shadow_sigil", "archmage_veyl", "fantasydimensions:bonecaller_scepter"},
				{"inferno_sigil", "ancient_inferno", "fantasydimensions:fire_dragon_egg"}};
			for (String[] b : bosses) {
				server.runCommand("tp @a 0 121 2 0 0");
				context.waitTicks(5);
				hold(server, b[0]);
				context.getInput().lookAt(0F, 12F);
				use(context);
				context.waitTicks(20);
				check(server.computeOnServer(s -> !s.overworld().getEntitiesOfClass(Entity.class, AREA,
					e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().equals(b[1])).isEmpty()),
					b[0] + " summons " + b[1] + " at the altar");
				check(server.computeOnServer(s -> s.getPlayerList().getPlayers().get(0).getMainHandItem().isEmpty()),
					"the sigil is used up");
				server.runCommand("tp @a 0 121 -12 0 0");
				context.waitTicks(30);
				check(server.computeOnServer(s -> viewers(s, b[1]) > 0), b[1] + " shows a boss bar");
				context.getInput().lookAt(0F, -15F);
				context.waitTicks(5);
				context.takeScreenshot("boss_" + b[1]);
				server.runCommand("damage @e[type=fantasydimensions:" + b[1] + ",limit=1] 200 minecraft:player_attack by @p");
				context.waitTicks(25);
				check(server.computeOnServer(s -> phase(s, b[1]) >= 2), b[1] + " enters phase 2 when wounded");
				context.waitTicks(40);
				context.takeScreenshot("boss_" + b[1] + "_phase2");
				server.runCommand("effect clear @e[type=fantasydimensions:" + b[1] + "]");
				server.runCommand("damage @e[type=fantasydimensions:" + b[1] + ",limit=1] 9999 minecraft:player_attack by @p");
				server.runCommand("kill @e[type=fantasydimensions:" + b[1] + "]");
				context.waitTicks(60);
				check(hasItem(server, b[2]), b[1] + " drops its rewards (" + b[2] + ")");
				server.runCommand("kill @e[type=item]");
				server.runCommand("kill @e[type=fantasydimensions:spirit_minion]");
				server.runCommand("kill @e[type=fantasydimensions:crystal_golem]");
				server.runCommand("kill @e[type=fantasydimensions:spell_bolt]");
			}
		}
	}

	private static int viewers(MinecraftServer s, String id) {
		return s.overworld().getEntitiesOfClass(Entity.class, AREA, e -> true).stream().mapToInt(e -> {
			if (!BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().equals(id)) {
				return 0;
			}
			return e instanceof GuardianBossEntity g ? g.bossBarViewers() : e instanceof AncientDragonEntity d ? d.bossBarViewers() : 0;
		}).max().orElse(0);
	}

	private static int phase(MinecraftServer s, String id) {
		return s.overworld().getEntitiesOfClass(Entity.class, AREA, e -> true).stream().mapToInt(e -> {
			if (!BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().equals(id)) {
				return 0;
			}
			return e instanceof GuardianBossEntity g ? g.bossPhase() : e instanceof AncientDragonEntity d ? d.bossPhase() : 0;
		}).max().orElse(0);
	}

	private static boolean hasItem(TestServerContext server, String id) {
		return server.computeOnServer(s -> s.overworld().getEntitiesOfClass(ItemEntity.class, AREA,
			e -> BuiltInRegistries.ITEM.getKey(e.getItem().getItem()).toString().equals(id)).size() > 0);
	}

	private static void hold(TestServerContext server, String item) {
		server.runCommand("item replace entity @p weapon.mainhand with fantasydimensions:" + item);
	}

	private static void use(ClientGameTestContext context) {
		context.waitTicks(3);
		context.getInput().pressKey(o -> o.keyUse);
		context.waitTicks(4);
	}

	private static void check(boolean ok, String what) {
		if (!ok) {
			throw new AssertionError("FAILED: " + what);
		}
		System.out.println("[FD TEST] ok: " + what);
	}
}
