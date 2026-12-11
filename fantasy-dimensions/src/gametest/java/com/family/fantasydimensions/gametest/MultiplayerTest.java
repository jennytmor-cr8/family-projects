package com.family.fantasydimensions.gametest;

import com.family.fantasydimensions.bestiary.Bestiary;
import com.family.fantasydimensions.boss.ModBosses;
import com.family.fantasydimensions.client.dragon.DragonScreen;
import com.family.fantasydimensions.creature.ModCreatures;
import com.family.fantasydimensions.dragon.DragonEntity;
import com.family.fantasydimensions.dragon.DragonGenes;
import com.family.fantasydimensions.dragon.DragonElement;
import com.family.fantasydimensions.dragon.DragonMenu;
import com.family.fantasydimensions.dragon.DragonStage;
import com.family.fantasydimensions.dragon.ModDragons;
import com.family.fantasydimensions.world.ModDimensions;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;

/** Joins a real dedicated server over the network and checks dragons, screens, Bestiary, boss bars and realm travel sync. */
public class MultiplayerTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Tests.enabled("multiplayer")) {
			return;
		}
		try (TestDedicatedServerContext server = context.worldBuilder().createServer();
				TestDedicatedServerConnection conn = server.connect()) {
			System.out.println("[FD TEST] ok: joined the dedicated server");
			String name = context.computeOnClient(c -> c.player.getGameProfile().name());
			server.runCommand("op " + name);
			server.runCommand("gamemode creative @a");
			Tests.waitForWorld(context);

			DragonGenes genes = new DragonGenes(DragonElement.ICE, 1.12F, 1.1F, 1.08F, 1.14F);
			server.runOnServer(s -> {
				ServerPlayer p = s.getPlayerList().getPlayers().get(0);
				DragonEntity d = ModDragons.ICE_DRAGON.create(p.level(), EntitySpawnReason.BREEDING);
				d.snapTo(p.getX() + 4, p.getY(), p.getZ() + 4, 0, 0);
				d.initFromEgg(genes, p);
				d.setGrowth(DragonStage.ADULT.growthNeeded());
				d.setCustomName(Component.literal("Frostwing"));
				p.level().addFreshEntity(d);
			});
			conn.waitForClientboundEntityUpdates(ModDragons.ICE_DRAGON);
			context.waitTicks(10);
			check(context.computeOnClient(c -> c.level.getEntitiesOfClass(DragonEntity.class, c.player.getBoundingBox().inflate(16)).stream()
				.anyMatch(d -> d.getCustomName() != null && d.getCustomName().getString().equals("Frostwing")
					&& d.stage() == DragonStage.ADULT && d.genes().stars() == genes.stars() && d.isTame())),
				"the client sees the dragon's name, stage, genes and owner");

			server.runOnServer(s -> {
				ServerPlayer p = s.getPlayerList().getPlayers().get(0);
				DragonEntity d = p.level().getEntitiesOfClass(DragonEntity.class, p.getBoundingBox().inflate(16)).get(0);
				DragonMenu.open(p, d);
			});
			context.waitTicks(10);
			check(context.computeOnClient(c -> c.gui.screen() instanceof DragonScreen), "the dragon screen opens over the network");
			context.takeScreenshot("multiplayer_dragon_screen");
			context.runOnClient(c -> c.player.closeContainer());
			context.waitTicks(5);

			server.runOnServer(s -> {
				ServerPlayer p = s.getPlayerList().getPlayers().get(0);
				Mob m = ModCreatures.LUMIFAWN.create(p.level(), EntitySpawnReason.COMMAND);
				m.snapTo(p.getX() - 3, p.getY(), p.getZ() + 3, 0, 0);
				m.setNoAi(true);
				p.level().addFreshEntity(m);
			});
			context.waitTicks(50);
			check(context.computeOnClient(c -> Bestiary.discovered(c.player).contains("lumifawn")), "Bestiary discoveries sync to the client");

			server.runCommand("execute as @a run fdrealm region crystal_isles");
			context.waitTicks(20);
			Tests.waitForWorld(context);
			check(context.computeOnClient(c -> c.level.dimension() == ModDimensions.SKY_REALM), "travel to the Sky Realm works on a dedicated server");
			server.runOnServer(s -> {
				ServerPlayer p = s.getPlayerList().getPlayers().get(0);
				Mob boss = ModBosses.CRYSTAL_COLOSSUS.create(p.level(), EntitySpawnReason.COMMAND);
				boss.snapTo(p.getX() + 8, p.getY(), p.getZ(), 0, 0);
				boss.setNoAi(true);
				p.level().addFreshEntity(boss);
			});
			context.waitTicks(40);
			check(context.computeOnClient(c -> c.gui.hud.getBossOverlay().shouldPlayMusic()), "the boss bar reaches the client");
			context.takeScreenshot("multiplayer_realm_boss");
		}
	}

	private static void check(boolean ok, String what) {
		if (!ok) {
			throw new AssertionError("FAILED: " + what);
		}
		System.out.println("[FD TEST] ok: " + what);
	}
}
