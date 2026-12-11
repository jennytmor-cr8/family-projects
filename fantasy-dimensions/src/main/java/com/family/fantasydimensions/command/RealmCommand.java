package com.family.fantasydimensions.command;

import com.family.fantasydimensions.world.ModDimensions;
import com.family.fantasydimensions.world.SkyRealmChunkGenerator;
import com.family.fantasydimensions.world.SkyRealmLayout;
import com.family.fantasydimensions.world.SkyRegion;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;

/**
 * {@code /fdrealm region <name>} — operator tool to fly to the boss arena of the nearest region of a type.
 * {@code /fdrealm info} — tells you which region you are in.
 */
public final class RealmCommand {
	private RealmCommand() {}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("fdrealm")
			.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
			.then(Commands.literal("region")
				.then(Commands.argument("name", StringArgumentType.word())
					.suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(SkyRegion.values()).map(r -> r.id), b))
					.executes(RealmCommand::goToRegion)))
			.then(Commands.literal("info").executes(RealmCommand::info))
			.then(Commands.literal("structure")
				.then(Commands.argument("kind", StringArgumentType.word())
					.suggests((c, b) -> SharedSuggestionProvider.suggest(new String[] {"temple", "tower", "dungeon", "village", "nest",
						"treasure", "arena", "grand_temple"}, b))
					.executes(RealmCommand::goToStructure)))
			.then(Commands.literal("dragon")
				.then(Commands.literal("tame").executes(ctx -> dragon(ctx, "tame")))
				.then(Commands.literal("grow").executes(ctx -> dragon(ctx, "grow")))
				.then(Commands.literal("level").executes(ctx -> dragon(ctx, "level")))));
	}

	private static SkyRealmLayout layout(ServerLevel realm) {
		return realm.getChunkSource().getGenerator() instanceof SkyRealmChunkGenerator g ? g.layout() : null;
	}

	private static int info(CommandContext<CommandSourceStack> ctx) {
		ServerLevel level = ctx.getSource().getLevel();
		SkyRealmLayout layout = layout(level);
		if (layout == null) {
			ctx.getSource().sendFailure(Component.literal("You are not in the Sky Realm."));
			return 0;
		}
		Vec3 p = ctx.getSource().getPosition();
		SkyRealmLayout.Column col = layout.column((int) p.x, (int) p.z);
		ctx.getSource().sendSuccess(() -> Component.literal("Region: " + col.region.id + (col.arena ? " (boss arena)" : "")), false);
		return 1;
	}

	private static int goToRegion(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		ServerPlayer player = ctx.getSource().getPlayerOrException();
		ServerLevel realm = ctx.getSource().getServer().getLevel(ModDimensions.SKY_REALM);
		SkyRealmLayout layout = realm == null ? null : layout(realm);
		String name = StringArgumentType.getString(ctx, "name");
		SkyRegion region = Arrays.stream(SkyRegion.values()).filter(r -> r.id.equals(name)).findFirst().orElse(null);
		if (layout == null || region == null) {
			ctx.getSource().sendFailure(Component.literal("Unknown region " + name));
			return 0;
		}
		double x, y, z;
		float yaw;
		if (region == SkyRegion.HEARTLAND) {
			x = 0.5;
			y = SkyRealmLayout.CENTRAL_TOP + 40;
			z = 150;
			yaw = 180;
		} else {
			SkyRealmLayout.RegionCell found = null;
			search:
			for (int r = 0; r < 8; r++) {
				for (int cx = -r; cx <= r; cx++) {
					for (int cz = -r; cz <= r; cz++) {
						if (Math.max(Math.abs(cx), Math.abs(cz)) != r) continue;
						SkyRealmLayout.RegionCell cell = layout.regionCell(cx, cz);
						if (cell.region() == region && !layout.inHeartlandZone(cell.centerX(), cell.centerZ())
							&& layout.nearestRegionCell(cell.centerX(), cell.centerZ()).equals(cell)) {
							found = cell;
							break search;
						}
					}
				}
			}
			if (found == null) {
				ctx.getSource().sendFailure(Component.literal("No " + name + " region found nearby"));
				return 0;
			}
			x = found.centerX() + 200.5;
			z = found.centerZ() + 0.5;
			y = region.baseTop + 70;
			yaw = 90;
		}
		player.teleport(new TeleportTransition(realm, new Vec3(x, y, z), Vec3.ZERO, yaw, 18f, TeleportTransition.DO_NOTHING));
		ctx.getSource().sendSuccess(() -> Component.literal("Flying to " + name), false);
		return 1;
	}

	/** Floor position of the last structure found by {@code /fdrealm structure} (used by tests). */
	public static volatile net.minecraft.core.BlockPos lastStructure;

	private static int goToStructure(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		ServerPlayer player = ctx.getSource().getPlayerOrException();
		ServerLevel realm = ctx.getSource().getServer().getLevel(ModDimensions.SKY_REALM);
		SkyRealmLayout layout = realm == null ? null : layout(realm);
		if (layout == null) {
			ctx.getSource().sendFailure(Component.literal("The Sky Realm is not loaded"));
			return 0;
		}
		String kind = StringArgumentType.getString(ctx, "kind");
		int px = player.level() == realm ? player.getBlockX() : 0;
		int pz = player.level() == realm ? player.getBlockZ() : 0;
		net.minecraft.core.BlockPos found = null;
		switch (kind) {
			case "grand_temple" -> found = new net.minecraft.core.BlockPos(0, layout.column(0, -60).top, -60);
			case "arena" -> {
				search:
				for (int r = 0; r < 8; r++) {
					for (int cx = -r; cx <= r; cx++) {
						for (int cz = -r; cz <= r; cz++) {
							SkyRealmLayout.RegionCell cell = layout.regionCell(Math.floorDiv(px, SkyRealmLayout.REGION_CELL) + cx,
								Math.floorDiv(pz, SkyRealmLayout.REGION_CELL) + cz);
							if (!layout.inHeartlandZone(cell.centerX(), cell.centerZ())
								&& layout.nearestRegionCell(cell.centerX(), cell.centerZ()).equals(cell)) {
								found = new net.minecraft.core.BlockPos(cell.centerX(), layout.column(cell.centerX(), cell.centerZ()).top, cell.centerZ());
								break search;
							}
						}
					}
				}
			}
			case "treasure" -> {
				double best = Double.MAX_VALUE;
				int gx = Math.floorDiv(px, SkyRealmLayout.HIDDEN_CELL), gz = Math.floorDiv(pz, SkyRealmLayout.HIDDEN_CELL);
				for (int cx = -6; cx <= 6; cx++) {
					for (int cz = -6; cz <= 6; cz++) {
						SkyRealmLayout.Island is = layout.hiddenIsland(gx + cx, gz + cz);
						if (is != null) {
							double d = Math.hypot(is.x() - px, is.z() - pz);
							SkyRealmLayout.Column col = layout.column(is.x(), is.z());
							if (d < best && col.hiddenTop != SkyRealmLayout.NO_TERRAIN) {
								best = d;
								found = new net.minecraft.core.BlockPos(is.x(), col.hiddenTop, is.z());
							}
						}
					}
				}
			}
			default -> {
				com.family.fantasydimensions.world.structure.SkyStructures.Kind want;
				try {
					want = com.family.fantasydimensions.world.structure.SkyStructures.Kind.valueOf(kind.toUpperCase(java.util.Locale.ROOT));
				} catch (IllegalArgumentException e) {
					ctx.getSource().sendFailure(Component.literal("Unknown structure " + kind));
					return 0;
				}
				double best = Double.MAX_VALUE;
				int gx = Math.floorDiv(px, SkyRealmLayout.ISLAND_CELL), gz = Math.floorDiv(pz, SkyRealmLayout.ISLAND_CELL);
				for (int cx = -30; cx <= 30; cx++) {
					for (int cz = -30; cz <= 30; cz++) {
						SkyRealmLayout.Island is = layout.islandInCell(gx + cx, gz + cz);
						if (is == null) {
							continue;
						}
						double d = Math.hypot(is.x() - px, is.z() - pz);
						if (d >= best) {
							continue;
						}
						SkyRealmLayout.Column col = layout.column(is.x(), is.z());
						if (com.family.fantasydimensions.world.structure.SkyStructures.kindFor(layout, is, col) == want) {
							best = d;
							found = new net.minecraft.core.BlockPos(is.x(), col.top, is.z());
						}
					}
				}
			}
		}
		if (found == null) {
			ctx.getSource().sendFailure(Component.literal("No " + kind + " found nearby"));
			return 0;
		}
		lastStructure = found;
		net.minecraft.core.BlockPos at = found;
		player.teleport(new TeleportTransition(realm, new Vec3(at.getX() + 22.5, at.getY() + 22, at.getZ() + 0.5), Vec3.ZERO, 90f, 38f,
			TeleportTransition.DO_NOTHING));
		ctx.getSource().sendSuccess(() -> Component.literal("Found " + kind + " at " + at.toShortString()), false);
		return 1;
	}

	/** Test helpers: tame / fully grow / level up the nearest dragon for the executing player. */
	private static int dragon(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx, String action)
		throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		net.minecraft.server.level.ServerPlayer player = ctx.getSource().getPlayerOrException();
		var list = player.level().getEntitiesOfClass(com.family.fantasydimensions.dragon.DragonEntity.class,
			player.getBoundingBox().inflate(16), d -> true);
		if (list.isEmpty()) {
			ctx.getSource().sendFailure(Component.literal("No dragon within 16 blocks."));
			return 0;
		}
		list.sort(java.util.Comparator.comparingDouble(player::distanceToSqr));
		var dragon = list.get(0);
		switch (action) {
			case "tame" -> {
				dragon.tame(player);
				dragon.setOrder(com.family.fantasydimensions.dragon.DragonOrder.FOLLOW);
			}
			case "grow" -> dragon.setGrowth(com.family.fantasydimensions.dragon.DragonStage.ADULT.growthNeeded());
			case "level" -> dragon.addExperience(100000);
			default -> {
			}
		}
		ctx.getSource().sendSuccess(() -> Component.literal("Dragon " + action + ": " + dragon.getDisplayName().getString()), true);
		return 1;
	}
}
