package com.family.fantasydimensions.gametest;

import com.family.fantasydimensions.FantasyDimensions;
import com.family.fantasydimensions.registry.ModItems;
import com.family.fantasydimensions.client.machine.InfuserScreen;
import com.family.fantasydimensions.combat.ModCombat;
import com.family.fantasydimensions.block.CrystalColor;
import com.family.fantasydimensions.machine.ArcaneInfuserBlockEntity;
import com.family.fantasydimensions.machine.ModMachines;
import com.family.fantasydimensions.machine.RunicCofferBlockEntity;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/**
 * Arcane Infuser runs an infusion, the Runic Coffer stores items and reports to comparators,
 * the infuser screen opens, and every original painting hangs on a wall (screenshot).
 */
public class MachineTest implements FabricClientGameTest {
	private static final String[] PAINTINGS = {"moonlit_stag", "wizard", "archer", "sky_dragon", "floating_isles", "crystal_grotto"};

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Tests.enabled("machines")) {
			return;
		}
		try (TestSingleplayerContext sp = context.worldBuilder().create()) {
			var server = sp.getServer();
			server.runCommand("gamemode creative @a");
			server.runCommand("time set 6000");
			server.runCommand("gamerule advance_time false");
			Tests.waitForWorld(context);
			BlockPos base = server.computeOnServer(s -> s.getPlayerList().getPlayers().get(0).blockPosition()).offset(0, 0, 0);
			BlockPos infuser = base.offset(-2, 0, 4);
			BlockPos coffer = base.offset(2, 0, 4);
			server.runOnServer(s -> {
				ServerLevel level = s.overworld();
				for (int x = -10; x <= 10; x++) {
					for (int z = -2; z <= 9; z++) {
						for (int y = 0; y <= 8; y++) {
							level.setBlockAndUpdate(base.offset(x, y, z), Blocks.AIR.defaultBlockState());
						}
						level.setBlockAndUpdate(base.offset(x, -1, z), com.family.fantasydimensions.registry.ModBlocks.POLISHED_SKYSTONE.defaultBlockState());
					}
					for (int y = 0; y <= 7; y++) {
						level.setBlockAndUpdate(base.offset(x, y, 9), Blocks.SMOOTH_QUARTZ.defaultBlockState());
					}
				}
				level.setBlockAndUpdate(infuser, ModMachines.ARCANE_INFUSER.defaultBlockState());
				level.setBlockAndUpdate(coffer, ModMachines.RUNIC_COFFER.defaultBlockState());
				ArcaneInfuserBlockEntity be = (ArcaneInfuserBlockEntity) level.getBlockEntity(infuser);
				be.setItem(ArcaneInfuserBlockEntity.INPUT, new ItemStack(ModItems.MAGMITE_INGOT));
				be.setItem(ArcaneInfuserBlockEntity.CATALYST, new ItemStack(ModCombat.DRAGON_SCALE));
				be.setItem(ArcaneInfuserBlockEntity.FUEL, new ItemStack(ModItems.CRYSTAL_SHARDS.get(CrystalColor.PURPLE)));
				// paintings along the wall, facing the player (north)
				int[] xs = {-9, -6, -4, -1, 4, 7};
				int[] ys = {2, 2, 2, 4, 2, 2};
				for (int i = 0; i < PAINTINGS.length; i++) {
					var holder = level.registryAccess().lookupOrThrow(Registries.PAINTING_VARIANT)
						.getOrThrow(ResourceKey.create(Registries.PAINTING_VARIANT, FantasyDimensions.id(PAINTINGS[i])));
					Painting p = new Painting(level, base.offset(xs[i], ys[i], 8), Direction.NORTH, holder);
					level.addFreshEntity(p);
				}
			});
			check(server.computeOnServer(s -> {
				var reg = s.registryAccess().lookupOrThrow(Registries.PAINTING_VARIANT);
				for (String id : PAINTINGS) {
					if (reg.get(ResourceKey.create(Registries.PAINTING_VARIANT, FantasyDimensions.id(id))).isEmpty()) {
						return false;
					}
				}
				return true;
			}), "all 6 original paintings are registered");
			check(server.computeOnServer(s -> s.overworld().getEntitiesOfClass(Painting.class,
				new net.minecraft.world.phys.AABB(base).inflate(14)).size()) == PAINTINGS.length, "all 6 paintings hang on the wall");
			check(server.computeOnServer(s -> s.overworld().registryAccess().lookupOrThrow(Registries.PAINTING_VARIANT)
				.getTagOrEmpty(net.minecraft.tags.PaintingVariantTags.PLACEABLE).iterator().hasNext()
				&& java.util.stream.StreamSupport.stream(s.overworld().registryAccess().lookupOrThrow(Registries.PAINTING_VARIANT)
					.getTagOrEmpty(net.minecraft.tags.PaintingVariantTags.PLACEABLE).spliterator(), false)
					.anyMatch(h -> h.is(FantasyDimensions.id("sky_dragon")))), "paintings can be placed from a vanilla painting item in survival");
			context.waitTicks(40);
			check(server.computeOnServer(s -> ((ArcaneInfuserBlockEntity) s.overworld().getBlockEntity(infuser))
				.getItem(ArcaneInfuserBlockEntity.FUEL).isEmpty()), "the infuser consumes a crystal shard for charge");
			context.waitTicks(200);
			check(server.computeOnServer(s -> {
				ArcaneInfuserBlockEntity be = (ArcaneInfuserBlockEntity) s.overworld().getBlockEntity(infuser);
				ItemStack out = be.getItem(ArcaneInfuserBlockEntity.RESULT);
				return out.is(ModItems.DRAGONSTEEL_INGOT) && out.getCount() == 2 && be.getItem(ArcaneInfuserBlockEntity.INPUT).isEmpty();
			}), "magmite + dragon scale infuse into 2 dragonsteel ingots");
			server.runOnServer(s -> {
				RunicCofferBlockEntity c = (RunicCofferBlockEntity) s.overworld().getBlockEntity(coffer);
				for (int i = 0; i < 20; i++) {
					c.setItem(i, new ItemStack(Items.DIAMOND, 64));
				}
				c.setChanged();
			});
			check(server.computeOnServer(s -> ((RunicCofferBlockEntity) s.overworld().getBlockEntity(coffer)).getContainerSize()) == 54,
				"the Runic Coffer holds 54 stacks");
			check(server.computeOnServer(s -> s.overworld().getBlockState(coffer)
				.getAnalogOutputSignal(s.overworld(), coffer, Direction.NORTH)) > 0, "the coffer drives a comparator");
			// interactive blocks: lamp toggles, runes ripple and fall asleep, redstone keeps a rune awake
			BlockPos lamp = base.offset(0, 1, 6);
			BlockPos runes = base.offset(-4, 0, 7);
			BlockPos powered = base.offset(5, 0, 7);
			server.runOnServer(s -> {
				ServerLevel level = s.overworld();
				level.setBlockAndUpdate(lamp, com.family.fantasydimensions.registry.ModBlocks.ARCANE_LAMP.defaultBlockState());
				for (int i = 0; i < 5; i++) {
					level.setBlockAndUpdate(runes.offset(i, 0, 0), com.family.fantasydimensions.registry.ModBlocks.STAR_RUNE_BLOCK.defaultBlockState());
				}
				level.setBlockAndUpdate(powered, com.family.fantasydimensions.registry.ModBlocks.SUN_RUNE_BLOCK.defaultBlockState());
				ServerPlayer p = s.getPlayerList().getPlayers().get(0);
				use(level, p, lamp);
				use(level, p, runes);
				level.setBlockAndUpdate(powered.above(), Blocks.REDSTONE_BLOCK.defaultBlockState());
			});
			check(server.computeOnServer(s -> !s.overworld().getBlockState(lamp).getValue(com.family.fantasydimensions.block.ArcaneLampBlock.LIT)
				&& s.overworld().getBlockState(lamp).getLightEmission() == 0), "clicking the Arcane Lamp turns it off");
			context.waitTicks(20);
			check(server.computeOnServer(s -> {
				for (int i = 0; i < 5; i++) {
					if (!s.overworld().getBlockState(runes.offset(i, 0, 0)).getValue(com.family.fantasydimensions.block.RuneBlock.LIT)) {
						return false;
					}
				}
				return true;
			}), "touching one rune wakes the whole row in a ripple");
			check(server.computeOnServer(s -> s.overworld().getBlockState(powered).getValue(com.family.fantasydimensions.block.RuneBlock.LIT)),
				"redstone wakes a rune");
			context.waitTicks(120);
			check(server.computeOnServer(s -> !s.overworld().getBlockState(runes).getValue(com.family.fantasydimensions.block.RuneBlock.LIT)),
				"runes fall asleep again");
			check(server.computeOnServer(s -> s.overworld().getBlockState(powered).getValue(com.family.fantasydimensions.block.RuneBlock.LIT)),
				"a powered rune stays awake");
			server.runOnServer(s -> {
				use(s.overworld(), s.getPlayerList().getPlayers().get(0), lamp);
				use(s.overworld(), s.getPlayerList().getPlayers().get(0), runes);
			});
			check(server.computeOnServer(s -> s.overworld().getBlockState(lamp).getValue(com.family.fantasydimensions.block.ArcaneLampBlock.LIT)),
				"clicking it again turns it back on");
			server.runCommand("tp @a " + base.getX() + ".5 " + base.getY() + " " + (base.getZ() - 1) + ".5 0 8");
			context.waitTicks(20);
			Tests.waitForWorld(context);
			context.waitTicks(20);
			context.takeScreenshot("machines_and_paintings");
			// refill and open the infuser screen mid-infusion
			server.runOnServer(s -> {
				ServerLevel level = s.overworld();
				ArcaneInfuserBlockEntity be = (ArcaneInfuserBlockEntity) level.getBlockEntity(infuser);
				be.setItem(ArcaneInfuserBlockEntity.RESULT, ItemStack.EMPTY);
				be.setItem(ArcaneInfuserBlockEntity.INPUT, new ItemStack(Items.BOOK));
				be.setItem(ArcaneInfuserBlockEntity.CATALYST, new ItemStack(ModItems.CRYSTAL_SHARDS.get(CrystalColor.PINK)));
				be.setItem(ArcaneInfuserBlockEntity.FUEL, new ItemStack(ModItems.CRYSTAL_SHARDS.get(CrystalColor.PURPLE), 5));
				ServerPlayer player = s.getPlayerList().getPlayers().get(0);
				player.openMenu(be);
			});
			context.waitTicks(80);
			check(context.computeOnClient(client -> client.gui.screen() instanceof InfuserScreen), "the Arcane Infuser screen opens");
			context.takeScreenshot("infuser_screen");
			context.waitTicks(100);
			check(server.computeOnServer(s -> ((ArcaneInfuserBlockEntity) s.overworld().getBlockEntity(infuser))
				.getItem(ArcaneInfuserBlockEntity.RESULT).is(Items.ENCHANTED_BOOK)), "a book infused with a crystal becomes an enchanted book");
		}
	}

	private static void use(ServerLevel level, ServerPlayer player, BlockPos pos) {
		var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos), Direction.NORTH, pos, false);
		level.getBlockState(pos).useWithoutItem(level, player, hit);
	}

	private static void check(boolean ok, String what) {
		if (!ok) {
			throw new AssertionError("FAILED: " + what);
		}
		System.out.println("[FD TEST] ok: " + what);
	}
}
