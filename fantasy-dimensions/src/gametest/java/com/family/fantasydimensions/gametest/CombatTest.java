package com.family.fantasydimensions.gametest;

import com.family.fantasydimensions.combat.SpellBoltEntity;
import com.family.fantasydimensions.combat.SpiritMinionEntity;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.phys.AABB;

/**
 * Uses the weapons, staffs, bows and armor sets in survival mode the way a player would (holding the item
 * and pressing the use key), and checks each one does what it promises. Also takes showcase screenshots.
 */
public class CombatTest implements FabricClientGameTest {
	private static final AABB AREA = new AABB(-30, 110, -30, 30, 160, 30);

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Tests.enabled("combat")) {
			return;
		}
		try (TestSingleplayerContext sp = context.worldBuilder().create()) {
			var server = sp.getServer();
			CURRENT = server;
			server.runCommand("gamerule advance_time false");
			server.runCommand("time set 6000");
			server.runCommand("gamerule spawn_mobs false");
			server.runCommand("fill -30 120 -30 30 120 30 minecraft:polished_andesite");
			server.runCommand("fill -30 121 -30 30 160 30 minecraft:air");
			server.runCommand("gamemode survival @a");
			server.runCommand("tp @a 0 121 0 0 0");
			server.runCommand("effect give @a minecraft:resistance infinite 4 true");
			server.runCommand("effect give @a minecraft:saturation infinite 1 true");
			context.waitTicks(20);

			// ---------------------------------------------------------------- showcase: armor stands
			String[][] sets = {{"moonsilver", "moonsilver_sword"}, {"infernal_knight", "magma_cleaver"},
				{"frost_knight", "frostbite_blade"}, {"void_knight", "nightspire_halberd"}, {"dragonscale", "skyshatter"}};
			for (int i = 0; i < sets.length; i++) {
				String s = "fantasydimensions:" + sets[i][0];
				server.runCommand("summon minecraft:armor_stand " + (-6 + i * 3) + " 121 8 {ShowArms:1b,NoBasePlate:1b,Rotation:[180f,0f],"
					+ "equipment:{head:{id:\"" + s + "_helmet\"},chest:{id:\"" + s + "_chestplate\"},legs:{id:\"" + s + "_leggings\"},"
					+ "feet:{id:\"" + s + "_boots\"},mainhand:{id:\"fantasydimensions:" + sets[i][1] + "\"}}}");
			}
			context.waitTicks(10);
			context.getInput().lookAt(0F, 12F);
			context.waitTicks(10);
			context.takeScreenshot("combat_armor_sets");
			server.runCommand("kill @e[type=minecraft:armor_stand]");

			// ---------------------------------------------------------------- frost nova (sword ability)
			husk("0 121 3", "a");
			husk("2 121 2", "a");
			context.waitTicks(5);
			hold(server, "frostbite_blade");
			use(context);
			System.out.println("[FD TEST] debug: " + server.computeOnServer(s -> {
				var pl = s.getPlayerList().getPlayers().get(0);
				StringBuilder b = new StringBuilder(pl.getMainHandItem() + " cd=" + pl.getCooldowns().isOnCooldown(pl.getMainHandItem())
					+ " pos=" + pl.position());
				for (LivingEntity e : foes(s, "a")) {
					b.append(" | ").append(e.getHealth()).append("/").append(e.getMaxHealth()).append(" ").append(e.getActiveEffects())
						.append(" at ").append(e.position());
				}
				return b.toString();
			}));
			check(server.computeOnServer(s -> foes(s, "a").stream().allMatch(e -> e.getHealth() < e.getMaxHealth()
				&& e.hasEffect(MobEffects.SLOWNESS))), "Frost Nova damages and slows nearby enemies");
			check(context.computeOnClient(c -> c.player.getCooldowns().isOnCooldown(c.player.getMainHandItem())), "ability goes on cooldown");
			check(server.computeOnServer(s -> s.getPlayerList().getPlayers().get(0).getMainHandItem().getDamageValue() > 0),
				"using the ability wears the weapon (survival)");
			server.runCommand("kill @e[tag=a]");

			// ---------------------------------------------------------------- lantern staff: homing orbs
			husk("6 121 10", "b");
			context.waitTicks(5);
			hold(server, "blue_lantern_staff");
			context.getInput().lookAt(0F, 0F);
			use(context);
			context.waitTicks(3);
			check(server.computeOnServer(s -> !s.overworld().getEntitiesOfClass(SpellBoltEntity.class, AREA, e -> true).isEmpty()),
				"lantern staff fires a spell orb");
			context.takeScreenshot("combat_spell_orb");
			server.waitFor(s -> foes(s, "b").stream().allMatch(e -> e.getHealth() < e.getMaxHealth()), 100);
			check(true, "homing orb curves to hit an enemy off to the side");
			server.runCommand("kill @e[tag=b]");

			// ---------------------------------------------------------------- orbit staff: summon spirits
			hold(server, "purple_orbit_staff");
			use(context);
			context.waitTicks(10);
			check(server.computeOnServer(s -> s.overworld().getEntitiesOfClass(SpiritMinionEntity.class, AREA, e -> true).size() == 2),
				"orbit staff summons two spirits");
			husk("0 121 6", "c");
			server.waitFor(s -> foes(s, "c").stream().allMatch(e -> e.getHealth() < e.getMaxHealth()), 200);
			check(true, "summoned spirits attack enemies");
			context.getInput().lookAt(0F, 10F);
			context.waitTicks(2);
			context.takeScreenshot("combat_spirits");
			server.runCommand("kill @e[tag=c]");
			server.runCommand("kill @e[type=fantasydimensions:spirit_minion]");

			// ---------------------------------------------------------------- storm rune greatsword: chain lightning
			husk("0 121 5", "d");
			husk("2 121 7", "d");
			context.waitTicks(5);
			hold(server, "stormrune_greatsword");
			context.getInput().lookAt(0F, 12F);
			context.waitTicks(2);
			use(context);
			context.waitTicks(3);
			check(server.computeOnServer(s -> foes(s, "d").stream().allMatch(e -> e.getHealth() < e.getMaxHealth())),
				"Storm Call strikes the target and chains to the next enemy");
			server.runCommand("kill @e[tag=d]");

			// ---------------------------------------------------------------- wingstone staff: teleport
			hold(server, "silver_wingstone_staff");
			context.getInput().lookAt(0F, 0F);
			double z0 = context.computeOnClient(c -> c.player.getZ());
			use(context);
			context.waitTicks(5);
			double z1 = context.computeOnClient(c -> c.player.getZ());
			check(z1 > z0 + 8, "wingstone staff teleports forward (" + z0 + " -> " + z1 + ")");
			server.runCommand("tp @a 0 121 0 0 0");

			// ---------------------------------------------------------------- phial staff: healing
			server.runCommand("effect clear @p minecraft:resistance");
			server.runCommand("damage @p 6 minecraft:generic");
			server.runCommand("effect give @a minecraft:resistance infinite 4 true");
			context.waitTicks(5);
			float hurt = server.computeOnServer(s -> s.getPlayerList().getPlayers().get(0).getHealth());
			hold(server, "lime_phial_staff");
			use(context);
			context.waitTicks(5);
			check(server.computeOnServer(s -> s.getPlayerList().getPlayers().get(0).getHealth()) > hurt, "phial staff heals");

			// ---------------------------------------------------------------- dragonbone bow
			server.runCommand("give @p minecraft:arrow 16");
			hold(server, "dragonbone_bow");
			context.getInput().lookAt(0F, -5F);
			context.getInput().holdKey(o -> o.keyUse);
			context.waitTicks(25);
			context.takeScreenshot("combat_bow_drawn");
			context.getInput().releaseKey(o -> o.keyUse);
			context.waitTicks(3);
			check(server.computeOnServer(s -> s.overworld().getEntitiesOfClass(AbstractArrow.class, AREA, a -> a.isOnFire()).size() >= 1),
				"dragonbone bow shoots flaming arrows");

			// ---------------------------------------------------------------- armor set bonuses
			for (String piece : new String[] {"head:helmet", "chest:chestplate", "legs:leggings", "feet:boots"}) {
				String[] p = piece.split(":");
				server.runCommand("item replace entity @p armor." + p[0] + " with fantasydimensions:infernal_knight_" + p[1]);
			}
			context.waitTicks(25);
			check(server.computeOnServer(s -> s.getPlayerList().getPlayers().get(0).hasEffect(MobEffects.FIRE_RESISTANCE)),
				"full Infernal Knight set grants fire immunity");
			for (String piece : new String[] {"head:helmet", "chest:chestplate", "legs:leggings", "feet:boots"}) {
				String[] p = piece.split(":");
				server.runCommand("item replace entity @p armor." + p[0] + " with fantasydimensions:void_knight_" + p[1]);
			}
			context.waitTicks(25);
			check(server.computeOnServer(s -> s.getPlayerList().getPlayers().get(0).hasEffect(MobEffects.NIGHT_VISION)),
				"full Void Knight set grants night vision");

			// first- and third-person views
			server.runCommand("kill @e[type=!minecraft:player]");
			context.getInput().lookAt(30F, 10F);
			for (String item : new String[] {"frostbite_blade", "skyshatter", "purple_lantern_staff", "moonsilver_spear", "glimmerwood_longbow"}) {
				hold(server, item);
				context.waitTicks(25);
				context.takeScreenshot("combat_hold_" + item);
			}
			hold(server, "skyshatter");
			context.waitTicks(5);
			context.runOnClient(c -> c.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
			context.waitTicks(5);
			context.takeScreenshot("combat_third_person");
			context.runOnClient(c -> c.options.setCameraType(CameraType.FIRST_PERSON));
			System.out.println("[FD TEST] combat test passed");
		}
	}

	private static void husk(String pos, String tag) {
		CURRENT.runCommand("summon minecraft:husk " + pos + " {NoAI:1b,PersistenceRequired:1b,Silent:1b,Tags:[\"" + tag + "\"]}");
	}

	private static net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext CURRENT;

	private static void hold(net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext server, String item) {
		CURRENT = server;
		server.runCommand("item replace entity @p weapon.mainhand with fantasydimensions:" + item);
	}

	private static void use(ClientGameTestContext context) {
		context.waitTicks(3); // let the held item sync to the client first
		context.getInput().pressKey(o -> o.keyUse);
		context.waitTicks(4);
	}

	private static java.util.List<LivingEntity> foes(MinecraftServer s, String tag) {
		return s.overworld().getEntitiesOfClass(LivingEntity.class, AREA, e -> e.entityTags().contains(tag));
	}

	private static void check(boolean ok, String what) {
		if (!ok) {
			throw new AssertionError("FAILED: " + what);
		}
		System.out.println("[FD TEST] ok: " + what);
	}
}
