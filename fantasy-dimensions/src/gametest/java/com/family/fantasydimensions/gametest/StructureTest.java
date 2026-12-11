package com.family.fantasydimensions.gametest;

import com.family.fantasydimensions.command.RealmCommand;
import com.family.fantasydimensions.world.ModDimensions;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.block.Blocks;

/**
 * Visits one of each structure in the Sky Realm, checks its loot chest is there and fills with loot,
 * checks nests hold eggs, dungeons hold spawners and arenas hold an altar, and takes screenshots.
 */
public class StructureTest implements FabricClientGameTest {
	// kind, chest offset from the structure's floor center
	private static final Object[][] KINDS = {
		{"grand_temple", new BlockPos(0, 2, 1)},
		{"temple", new BlockPos(0, 2, 1)},
		{"tower", new BlockPos(-2, 15, 0)},
		{"village", new BlockPos(-9, 1, -8)},
		{"dungeon", new BlockPos(-5, -13, 0)},
		{"nest", new BlockPos(-3, 1, 2)},
		{"treasure", new BlockPos(-3, -5, -3)},
		{"arena", new BlockPos(0, 1, -4)},
	};

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Tests.enabled("structures")) {
			return;
		}
		context.runOnClient(client -> client.options.renderDistance().set(8));
		try (TestSingleplayerContext sp = context.worldBuilder().create()) {
			var server = sp.getServer();
			server.runCommand("gamemode spectator @a");
			server.runCommand("time set 6000");
			server.runCommand("gamerule advance_time false");
			for (Object[] k : KINDS) {
				String kind = (String) k[0];
				BlockPos chestOffset = (BlockPos) k[1];
				RealmCommand.lastStructure = null;
				server.runCommand("execute as @a run fdrealm structure " + kind);
				context.waitTicks(10);
				BlockPos origin = RealmCommand.lastStructure;
				check(origin != null, "found a " + kind);
				Tests.waitForWorld(context);
				context.waitTicks(30);
				context.takeScreenshot("structure_" + kind);
				BlockPos chest = origin.offset(chestOffset);
				check(server.computeOnServer(s -> {
					ServerLevel realm = s.getLevel(ModDimensions.SKY_REALM);
					realm.getChunk(chest);
					return realm.getBlockState(chest).is(Blocks.CHEST);
				}), kind + " has its loot chest at " + chest.toShortString());
				check(server.computeOnServer(s -> {
					ServerLevel realm = s.getLevel(ModDimensions.SKY_REALM);
					if (realm.getBlockEntity(chest) instanceof RandomizableContainer rc && rc.getLootTable() != null) {
						rc.unpackLootTable(null);
						return !((Container) rc).isEmpty();
					}
					return false;
				}), kind + " chest fills with loot");
				switch (kind) {
					case "nest" -> check(server.computeOnServer(s -> s.getLevel(ModDimensions.SKY_REALM).getBlockState(origin.above())
						.getBlock() instanceof com.family.fantasydimensions.dragon.DragonEggBlock), "the nest holds a dragon egg");
					case "dungeon" -> {
						check(server.computeOnServer(s -> s.getLevel(ModDimensions.SKY_REALM).getBlockState(origin.offset(0, -13, 0))
							.is(Blocks.SPAWNER)), "the dungeon has a monster spawner");
						server.runCommand("execute in fantasydimensions:sky_realm run tp @a " + origin.getX() + " " + (origin.getY() - 12)
							+ " " + (origin.getZ() + 4) + " 180 15");
						context.waitTicks(10);
						Tests.waitForWorld(context);
						context.takeScreenshot("structure_dungeon_inside");
					}
					case "treasure" -> {
						server.runCommand("execute in fantasydimensions:sky_realm run tp @a " + (origin.getX() + 2) + " " + (origin.getY() - 4)
							+ " " + (origin.getZ() + 2) + " 135 20");
						context.waitTicks(10);
						Tests.waitForWorld(context);
						context.takeScreenshot("structure_treasure_inside");
					}
					case "tower" -> {
						server.runCommand("execute in fantasydimensions:sky_realm run tp @a " + origin.getX() + " " + (origin.getY() + 1)
							+ " " + (origin.getZ() + 1) + " 180 10");
						context.waitTicks(10);
						Tests.waitForWorld(context);
						context.takeScreenshot("structure_tower_inside");
					}
					case "arena" -> check(server.computeOnServer(s -> s.getLevel(ModDimensions.SKY_REALM).getBlockState(origin.above())
						.is(com.family.fantasydimensions.boss.ModBosses.ANCIENT_ALTAR)), "the arena has an Ancient Altar");
					default -> {
					}
				}
			}
		}
	}

	private static void check(boolean ok, String what) {
		if (!ok) {
			throw new AssertionError("FAILED: " + what);
		}
		System.out.println("[FD TEST] ok: " + what);
	}
}
