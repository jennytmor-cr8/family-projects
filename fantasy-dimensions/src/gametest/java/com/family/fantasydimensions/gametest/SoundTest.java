package com.family.fantasydimensions.gametest;

import com.family.fantasydimensions.FantasyDimensions;
import com.family.fantasydimensions.boss.ModBosses;
import com.family.fantasydimensions.registry.ModSounds;
import com.family.fantasydimensions.world.ModDimensions;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.Music;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;

/** Every Fantasy Dimensions sound event resolves to real files; region and boss music are chosen in the Sky Realm. */
public class SoundTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Tests.enabled("sounds")) {
			return;
		}
		try (TestSingleplayerContext sp = context.worldBuilder().create()) {
			var server = sp.getServer();
			Tests.waitForWorld(context);
			String missing = context.computeOnClient(client -> {
				StringBuilder bad = new StringBuilder();
				int events = 0;
				for (Identifier id : BuiltInRegistries.SOUND_EVENT.keySet()) {
					if (!id.getNamespace().equals(FantasyDimensions.MOD_ID)) {
						continue;
					}
					events++;
					WeighedSoundEvents w = client.getSoundManager().getSoundEvent(id);
					if (w == null) {
						bad.append(" no-event:").append(id);
						continue;
					}
					var file = w.getSound(net.minecraft.util.RandomSource.create()).getPath();
					if (client.getResourceManager().getResource(file).isEmpty()) {
						bad.append(" no-file:").append(file);
					}
				}
				return events + ":" + bad;
			});
			check(missing.endsWith(":") && Integer.parseInt(missing.split(":")[0]) == 57,
				"all 57 sound events (53 effects, 4 music) load with their files (" + missing + ")");

			server.runCommand("gamemode spectator @a");
			server.runCommand("execute as @a run fdrealm region heartland");
			context.waitTicks(20);
			Tests.waitForWorld(context);
			context.waitTicks(20);
			String music = context.computeOnClient(c -> {
				Music m = c.getSituationalMusic();
				return m == null ? "none" : m.sound().unwrapKey().map(k -> k.identifier().toString()).orElse("?");
			});
			check(music.equals("fantasydimensions:music.realm_calm"), "the Heartland plays the calm realm music (" + music + ")");

			server.runOnServer(s -> {
				var player = s.getPlayerList().getPlayers().get(0);
				var level = s.getLevel(ModDimensions.SKY_REALM);
				Mob boss = ModBosses.CRYSTAL_COLOSSUS.create(level, EntitySpawnReason.COMMAND);
				boss.snapTo(player.getX() + 6, player.getY(), player.getZ(), 0, 0);
				boss.setNoAi(true);
				level.addFreshEntity(boss);
			});
			context.waitTicks(40);
			music = context.computeOnClient(c -> {
				Music m = c.getSituationalMusic();
				return m == null ? "none" : m.sound().unwrapKey().map(k -> k.identifier().toString()).orElse("?");
			});
			check(music.equals("fantasydimensions:music.boss"), "a boss fight in the Sky Realm plays Wings of the Ancients (" + music + ")");
			check(ModSounds.MUSIC_BOSS.isBound(), "boss music event is registered");
		}
	}

	private static void check(boolean ok, String what) {
		if (!ok) {
			throw new AssertionError("FAILED: " + what);
		}
		System.out.println("[FD TEST] ok: " + what);
	}
}
