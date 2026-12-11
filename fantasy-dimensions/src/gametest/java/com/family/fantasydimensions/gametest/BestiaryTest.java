package com.family.fantasydimensions.gametest;

import com.family.fantasydimensions.FantasyDimensions;
import com.family.fantasydimensions.bestiary.Bestiary;
import com.family.fantasydimensions.bestiary.BestiaryItem;
import com.family.fantasydimensions.client.bestiary.BestiaryScreen;
import com.family.fantasydimensions.creature.ModCreatures;
import com.family.fantasydimensions.dragon.ModDragons;
import com.family.fantasydimensions.registry.ModAdvancements;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

/** The Realm Bestiary discovers creatures you see, syncs them to the client and shows them; advancements load and award. */
public class BestiaryTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Tests.enabled("bestiary")) {
			return;
		}
		try (TestSingleplayerContext sp = context.worldBuilder().create()) {
			var server = sp.getServer();
			server.runCommand("gamemode survival @a");
			server.runCommand("time set 6000");
			server.runCommand("gamerule advance_time false");
			Tests.waitForWorld(context);

			int ours = server.computeOnServer(s -> (int) s.getAdvancements().getAllAdvancements().stream()
				.filter(h -> h.id().getNamespace().equals(FantasyDimensions.MOD_ID) && !h.id().getPath().startsWith("recipes/")).count());
			check(ours == 27, "all 27 Fantasy Dimensions advancements load (" + ours + ")");
			check(done(server, "root"), "the Fantasy Dimensions tab opens right away");

			// seeing a lumifawn and a fire dragon discovers them
			server.runOnServer(s -> {
				ServerPlayer p = player(s);
				spawn(s, ModCreatures.LUMIFAWN, p.blockPosition().offset(0, 0, 4));
				spawn(s, ModDragons.FIRE_DRAGON, p.blockPosition().offset(3, 0, 6));
			});
			server.runCommand("tp @a ~ ~ ~ 0 10");
			context.waitTicks(60);
			check(server.computeOnServer(s -> Bestiary.discovered(player(s)).containsAll(java.util.List.of("lumifawn", "fire_dragon"))),
				"looking at a Lumifawn and a Fire Dragon discovers both");
			context.waitTicks(5);
			check(context.computeOnClient(c -> Bestiary.discovered(c.player).contains("lumifawn")), "discoveries sync to the client");

			// the book: crafted item awards "Field Notes", opens the screen
			server.runOnServer(s -> player(s).getInventory().add(new ItemStack(Bestiary.BOOK)));
			context.waitTicks(5);
			check(done(server, "bestiary"), "getting the Realm Bestiary awards Field Notes");
			context.runOnClient(c -> BestiaryItem.opener.run());
			context.waitTicks(10);
			check(context.computeOnClient(c -> c.gui.screen() instanceof BestiaryScreen), "the Bestiary screen opens");
			context.runOnClient(c -> {
				BestiaryScreen s = (BestiaryScreen) c.gui.screen();
				s.turn(-s.page());
			});
			context.waitTicks(5);
			context.takeScreenshot("bestiary_lumifawn");
			context.runOnClient(c -> ((BestiaryScreen) c.gui.screen()).turn(4));
			context.waitTicks(5);
			context.takeScreenshot("bestiary_undiscovered");
			context.runOnClient(c -> ((BestiaryScreen) c.gui.screen()).turn(4));
			context.waitTicks(5);
			context.takeScreenshot("bestiary_fire_dragon");
			context.runOnClient(c -> c.gui.setScreen(null));

			// discovery advancements
			server.runOnServer(s -> {
				ServerPlayer p = player(s);
				for (int i = 0; i < 8; i++) {
					Bestiary.discover(p, Bestiary.ENTRIES.get(i).type());
				}
			});
			check(done(server, "bestiary_half"), "9 discoveries award Naturalist");
			check(!done(server, "bestiary_all"), "Keeper of the Bestiary needs every entry");
			server.runOnServer(s -> Bestiary.ENTRIES.forEach(e -> Bestiary.discover(player(s), e.type())));
			check(done(server, "bestiary_all"), "every entry awards Keeper of the Bestiary");
			context.runOnClient(c -> BestiaryItem.opener.run());
			context.waitTicks(10);
			context.runOnClient(c -> {
				BestiaryScreen s = (BestiaryScreen) c.gui.screen();
				s.turn(Bestiary.ENTRIES.size() - 1 - s.page());
			});
			context.waitTicks(5);
			context.takeScreenshot("bestiary_ancient_abyss");
			context.runOnClient(c -> c.gui.setScreen(null));

			// code-awarded advancements
			server.runOnServer(s -> ModAdvancements.award(player(s), "hatch"));
			check(done(server, "hatch"), "hatching awards It's Hatching!");
			context.runOnClient(c -> {
				var adv = c.player.connection.getAdvancements();
				c.gui.setScreen(new net.minecraft.client.gui.screens.advancements.AdvancementsScreen(adv));
				adv.setSelectedTab(adv.get(FantasyDimensions.id("root")), true);
			});
			context.waitTicks(20);
			context.takeScreenshot("advancements_tab");
			context.runOnClient(c -> c.gui.setScreen(null));
		}
	}

	private static void spawn(MinecraftServer s, EntityType<? extends Mob> type, BlockPos pos) {
		Mob mob = type.create(s.overworld(), EntitySpawnReason.COMMAND);
		mob.snapTo(pos.getX() + 0.5, s.overworld().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()),
			pos.getZ() + 0.5, 180F, 0F);
		mob.setNoAi(true);
		s.overworld().addFreshEntity(mob);
	}

	private static ServerPlayer player(MinecraftServer s) {
		return s.getPlayerList().getPlayers().get(0);
	}

	private static boolean done(net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext server, String id) {
		return server.computeOnServer(s -> {
			AdvancementHolder h = s.getAdvancements().get(FantasyDimensions.id(id));
			return h != null && player(s).getAdvancements().getOrStartProgress(h).isDone();
		});
	}

	private static void check(boolean ok, String what) {
		if (!ok) {
			throw new AssertionError("FAILED: " + what);
		}
		System.out.println("[FD TEST] ok: " + what);
	}
}
