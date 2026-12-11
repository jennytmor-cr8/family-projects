package com.family.fantasydimensions.gametest;

import com.family.fantasydimensions.bestiary.Bestiary;
import com.family.fantasydimensions.creature.ModCreatures;
import com.family.fantasydimensions.dragon.DragonElement;
import com.family.fantasydimensions.dragon.DragonEntity;
import com.family.fantasydimensions.dragon.DragonGenes;
import com.family.fantasydimensions.dragon.DragonOrder;
import com.family.fantasydimensions.dragon.DragonStage;
import com.family.fantasydimensions.dragon.ModDragons;
import com.family.fantasydimensions.machine.ArcaneInfuserBlockEntity;
import com.family.fantasydimensions.machine.ModMachines;
import com.family.fantasydimensions.machine.RunicCofferBlockEntity;
import com.family.fantasydimensions.registry.ModAttachments;
import com.family.fantasydimensions.registry.ModItems;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Saves a world, quits, reopens it and checks dragons, Bestiary, machines and travel data all come back intact. */
public class PersistenceTest implements FabricClientGameTest {
	private static final DragonGenes GENES = new DragonGenes(DragonElement.FIRE, 1.05F, 0.92F, 1.1F, 0.98F);

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Tests.enabled("persistence")) {
			return;
		}
		UUID dragonId;
		BlockPos infuser;
		BlockPos coffer;
		TestWorldSave save;
		try (TestSingleplayerContext sp = context.worldBuilder().create()) {
			var server = sp.getServer();
			server.runCommand("gamemode creative @a");
			Tests.waitForWorld(context);
			BlockPos base = server.computeOnServer(s -> player(s).blockPosition());
			infuser = base.offset(-2, 0, 3);
			coffer = base.offset(2, 0, 3);
			dragonId = server.computeOnServer(s -> {
				ServerPlayer p = player(s);
				Level level = s.overworld();
				DragonEntity d = ModDragons.FIRE_DRAGON.create(level, EntitySpawnReason.BREEDING);
				d.snapTo(base.getX() + 0.5, base.getY(), base.getZ() + 5.5, 0, 0);
				d.initFromEgg(GENES, p);
				d.setGrowth(DragonStage.ADULT.growthNeeded());
				d.addExperience(600);
				d.setCustomName(Component.literal("Ember"));
				d.setOrder(DragonOrder.SIT);
				d.setItemSlot(EquipmentSlot.SADDLE, new ItemStack(Items.SADDLE));
				d.setItemSlot(EquipmentSlot.BODY, new ItemStack(ModDragons.MOONSILVER_DRAGON_ARMOR));
				d.bag().setItem(0, new ItemStack(Items.DIAMOND, 7));
				level.addFreshEntity(d);
				Bestiary.discover(p, ModCreatures.LUMIFAWN);
				p.setAttached(ModAttachments.REALM_RETURN_POS, GlobalPos.of(Level.OVERWORLD, base.offset(10, 0, 10)));
				level.setBlockAndUpdate(infuser, ModMachines.ARCANE_INFUSER.defaultBlockState());
				var be = (ArcaneInfuserBlockEntity) level.getBlockEntity(infuser);
				be.setItem(ArcaneInfuserBlockEntity.INPUT, new ItemStack(Items.BOOK, 3));
				be.setItem(ArcaneInfuserBlockEntity.RESULT, new ItemStack(ModItems.DRAGONSTEEL_INGOT, 4));
				level.setBlockAndUpdate(coffer, ModMachines.RUNIC_COFFER.defaultBlockState());
				((RunicCofferBlockEntity) level.getBlockEntity(coffer)).setItem(53, new ItemStack(Items.EMERALD, 33));
				return d.getUUID();
			});
			context.waitTicks(20);
			save = sp.getWorldSave();
		}
		System.out.println("[FD TEST] ok: world saved and closed");

		try (TestSingleplayerContext sp = save.open()) {
			var server = sp.getServer();
			Tests.waitForWorld(context);
			context.waitTicks(20);
			check(server, s -> s.overworld().getEntity(dragonId) instanceof DragonEntity, "the dragon is still there after reloading");
			check(server, s -> dragon(s, dragonId).genes().equals(GENES), "its genes are unchanged");
			check(server, s -> dragon(s, dragonId).stage() == DragonStage.ADULT, "it is still an adult");
			check(server, s -> dragon(s, dragonId).dragonLevel() > 1, "it kept its level (" + server.computeOnServer(x -> dragon(x, dragonId).dragonLevel()) + ")");
			check(server, s -> "Ember".equals(dragon(s, dragonId).getCustomName().getString()), "it kept its name");
			check(server, s -> dragon(s, dragonId).order() == DragonOrder.SIT, "it kept its order (sit)");
			check(server, s -> player(s).getUUID().equals(dragon(s, dragonId).getOwner() == null ? null : dragon(s, dragonId).getOwner().getUUID()),
				"it still belongs to its owner");
			check(server, s -> dragon(s, dragonId).getItemBySlot(EquipmentSlot.SADDLE).is(Items.SADDLE)
				&& dragon(s, dragonId).getItemBySlot(EquipmentSlot.BODY).is(ModDragons.MOONSILVER_DRAGON_ARMOR), "it kept its saddle and armor");
			check(server, s -> dragon(s, dragonId).bag().getItem(0).getCount() == 7, "its bag still holds 7 diamonds");
			check(server, s -> Bestiary.discovered(player(s)).contains("lumifawn"), "Bestiary discoveries were saved");
			check(context.computeOnClient(c -> Bestiary.discovered(c.player).contains("lumifawn")), "and synced again on join");
			check(server, s -> {
				var be = (ArcaneInfuserBlockEntity) s.overworld().getBlockEntity(infuser);
				return be.getItem(ArcaneInfuserBlockEntity.INPUT).getCount() == 3
					&& be.getItem(ArcaneInfuserBlockEntity.RESULT).is(ModItems.DRAGONSTEEL_INGOT);
			}, "the Arcane Infuser kept its items");
			check(server, s -> ((RunicCofferBlockEntity) s.overworld().getBlockEntity(coffer)).getItem(53).getCount() == 33,
				"the Runic Coffer kept its items");
			check(server, s -> player(s).getAttached(ModAttachments.REALM_RETURN_POS) != null, "the realm return point was saved");
		}
	}

	private static DragonEntity dragon(MinecraftServer s, UUID id) {
		return (DragonEntity) s.overworld().getEntity(id);
	}

	private static ServerPlayer player(MinecraftServer s) {
		return s.getPlayerList().getPlayers().get(0);
	}

	private static void check(TestServerContext server, java.util.function.Predicate<MinecraftServer> test, String what) {
		check(server.computeOnServer(test::test), what);
	}

	private static void check(boolean ok, String what) {
		if (!ok) {
			throw new AssertionError("FAILED: " + what);
		}
		System.out.println("[FD TEST] ok: " + what);
	}
}
