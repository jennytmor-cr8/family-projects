package com.family.fantasydimensions.world.structure;

import com.family.fantasydimensions.boss.ModBosses;
import com.family.fantasydimensions.creature.ModCreatures;
import com.family.fantasydimensions.dragon.DragonElement;
import com.family.fantasydimensions.dragon.ModDragons;
import com.family.fantasydimensions.registry.ModBlocks;
import com.family.fantasydimensions.world.SkyRealmLayout;
import com.family.fantasydimensions.world.SkyRegion;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.LegacyRandomSource;

/**
 * Builds the Sky Realm's structures while chunks are decorated. Every island is decorated once, by the
 * chunk that holds its center, so structures never cross more than one chunk outwards (the area a
 * decorating chunk may write to). The kind of structure depends on the island's region.
 *
 * <ul>
 *   <li>Sky temples: open pillared halls with a stepped roof and a treasure chest</li>
 *   <li>Magic towers: three-floor round towers with library, alchemy floor and a chest at the top</li>
 *   <li>Dungeons: buried rooms with a monster spawner and two chests, reached by a ladder shaft</li>
 *   <li>Abandoned villages: crumbling houses around a well</li>
 *   <li>Dragon nests: bowls of nest material with dragon eggs, bones and scales</li>
 *   <li>Treasure chambers: sealed vaults on the hidden islands high above</li>
 *   <li>Boss arenas: a rune circle around an Ancient Altar, with a chest holding the region's sigil</li>
 * </ul>
 */
public final class SkyStructures {
	private SkyStructures() {
	}

	/** Fixed landmarks on the central island so new arrivals find structures straight away. */
	private static final int[][] CENTRAL_SITES = {
		{0, -60, 0}, // grand temple
		{-84, 36, 1}, // village
		{76, 28, 2}, // magic tower
		{36, -112, 3}, // dungeon
	};

	public static void decorate(WorldGenLevel level, ChunkAccess chunk, SkyRealmLayout layout) {
		int minX = chunk.getPos().getMinBlockX();
		int minZ = chunk.getPos().getMinBlockZ();
		for (int[] c : CENTRAL_SITES) {
			if (c[0] >= minX && c[0] < minX + 16 && c[1] >= minZ && c[1] < minZ + 16) {
				SkyRealmLayout.Column col = layout.column(c[0], c[1]);
				if (col.hasTerrain() && col.water == SkyRealmLayout.NO_TERRAIN) {
					Builder b = builder(level, layout, c[0], col.top, c[1]);
					Palette p = Palette.of(SkyRegion.HEARTLAND);
					switch (c[2]) {
						case 0 -> temple(b, p, true);
						case 1 -> village(b, p);
						case 2 -> tower(b, p);
						default -> dungeon(b, p, ModCreatures.SHADE_WRAITH);
					}
				}
			}
		}
		for (SkyRealmLayout.Site site : layout.sitesCenteredIn(minX, minZ)) {
			SkyRealmLayout.Island is = site.island();
			SkyRealmLayout.Column col = layout.column(is.x(), is.z());
			switch (site.kind()) {
				case ARENA -> {
					if (col.hasTerrain()) {
						arena(builder(level, layout, is.x(), col.top, is.z()), is.region(), layout.siteRandom(is.x(), is.z(), 509));
					}
				}
				case HIDDEN -> {
					if (col.hiddenTop != SkyRealmLayout.NO_TERRAIN) {
						treasure(builder(level, layout, is.x(), col.hiddenTop, is.z()), Palette.of(SkyRegion.HEARTLAND));
					}
				}
				default -> {
					if (col.hasTerrain() && col.water == SkyRealmLayout.NO_TERRAIN) {
						island(level, layout, is, col);
					}
				}
			}
		}
	}

	private static Builder builder(WorldGenLevel level, SkyRealmLayout layout, int x, int y, int z) {
		RandomSource random = new LegacyRandomSource(layout.seed() ^ (x * 341873128712L + z * 132897987541L));
		return new Builder(level, new BlockPos(x, y, z), random);
	}

	/** The structures an ordinary island can carry. */
	public enum Kind { NONE, TEMPLE, TOWER, DUNGEON, VILLAGE, NEST, TREASURE }

	/** Which structure (if any) the given island gets. Pure function of the world seed and the island. */
	public static Kind kindFor(SkyRealmLayout layout, SkyRealmLayout.Island is, SkyRealmLayout.Column col) {
		if (!col.hasTerrain() || col.water != SkyRealmLayout.NO_TERRAIN) {
			return Kind.NONE;
		}
		double r = layout.siteRandom(is.x(), is.z(), 501);
		boolean big = is.radius() >= 18;
		boolean deep = col.top - col.bottom >= 18;
		return switch (is.region()) {
			case HEARTLAND -> r < 0.15 ? Kind.TEMPLE : r < 0.30 && big ? Kind.VILLAGE : r < 0.38 ? Kind.TOWER : Kind.NONE;
			case GLIMMERWOOD -> r < 0.20 ? Kind.TOWER : r < 0.32 && big ? Kind.VILLAGE : r < 0.40 ? Kind.TEMPLE : Kind.NONE;
			case CRYSTAL_ISLES -> r < 0.20 ? Kind.TOWER : r < 0.32 && deep ? Kind.TREASURE : Kind.NONE;
			case RUINED_EXPANSE -> r < 0.25 ? Kind.TEMPLE : r < 0.45 && big ? Kind.VILLAGE : r < 0.60 && deep ? Kind.DUNGEON : Kind.NONE;
			case CASCADE_ISLES -> r < 0.20 ? Kind.TEMPLE : r < 0.40 ? Kind.NEST : Kind.NONE;
			case DRAGON_PEAKS -> r < 0.55 ? Kind.NEST : Kind.NONE;
			case SHADOW_WILDS -> r < 0.35 && deep ? Kind.DUNGEON : r < 0.50 ? Kind.TOWER : Kind.NONE;
			case FROST_ISLES, EMBER_ISLES -> r < 0.30 ? Kind.NEST : r < 0.45 && deep ? Kind.DUNGEON : Kind.NONE;
			case STORM_SPIRES -> r < 0.25 ? Kind.TOWER : r < 0.50 ? Kind.NEST : Kind.NONE;
		};
	}

	/** The element of the dragon eggs in a nest on this island. */
	public static DragonElement nestElement(SkyRealmLayout layout, SkyRealmLayout.Island is) {
		return switch (is.region()) {
			case EMBER_ISLES -> DragonElement.FIRE;
			case FROST_ISLES -> DragonElement.ICE;
			case STORM_SPIRES -> DragonElement.LIGHTNING;
			case CASCADE_ISLES -> DragonElement.WATER;
			default -> DragonElement.values()[(int) (layout.siteRandom(is.x(), is.z(), 502) * 4)];
		};
	}

	private static int footprint(Kind kind) {
		return switch (kind) {
			case TEMPLE, NEST -> 9;
			case TOWER -> 7;
			case DUNGEON, TREASURE -> 6;
			case VILLAGE -> 17;
			case NONE -> 0;
		};
	}

	/** True if (x, z) lies on a structure's footprint, so trees and plants should not grow there. */
	public static boolean occupied(SkyRealmLayout layout, int x, int z) {
		for (int[] c : CENTRAL_SITES) {
			int r = c[2] == 0 ? 14 : c[2] == 1 ? 17 : c[2] == 2 ? 7 : 4;
			if (Math.abs(x - c[0]) <= r + 2 && Math.abs(z - c[1]) <= r + 2) {
				return true;
			}
		}
		if (!layout.inHeartlandZone(x, z)) {
			SkyRealmLayout.RegionCell cell = layout.nearestRegionCell(x, z);
			if (Math.abs(x - cell.centerX()) <= 18 && Math.abs(z - cell.centerZ()) <= 18) {
				return true;
			}
		}
		int gx = Math.floorDiv(x, SkyRealmLayout.ISLAND_CELL), gz = Math.floorDiv(z, SkyRealmLayout.ISLAND_CELL);
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				SkyRealmLayout.Island is = layout.islandInCell(gx + dx, gz + dz);
				if (is == null || Math.abs(x - is.x()) > 20 || Math.abs(z - is.z()) > 20) {
					continue;
				}
				int r = footprint(kindFor(layout, is, layout.column(is.x(), is.z())));
				if (r > 0 && Math.abs(x - is.x()) <= r + 2 && Math.abs(z - is.z()) <= r + 2) {
					return true;
				}
			}
		}
		return false;
	}

	private static EntityType<?> dungeonMonster(SkyRegion region) {
		return switch (region) {
			case RUINED_EXPANSE -> ModCreatures.RUIN_SENTINEL;
			case FROST_ISLES -> ModCreatures.FROST_WOLF;
			case EMBER_ISLES -> ModCreatures.EMBER_IMP;
			default -> ModCreatures.SHADE_WRAITH;
		};
	}

	private static void island(WorldGenLevel level, SkyRealmLayout layout, SkyRealmLayout.Island is, SkyRealmLayout.Column col) {
		Kind kind = kindFor(layout, is, col);
		if (kind == Kind.NONE) {
			return;
		}
		Builder b = builder(level, layout, is.x(), col.top, is.z());
		Palette p = Palette.of(is.region());
		switch (kind) {
			case TEMPLE -> temple(b, p, false);
			case TOWER -> tower(b, p);
			case DUNGEON -> dungeon(b, p, dungeonMonster(is.region()));
			case VILLAGE -> village(b, p);
			case NEST -> nest(b, nestElement(layout, is), is.region().stone());
			case TREASURE -> treasure(b, p);
			default -> {
			}
		}
	}

	private static Function<RandomSource, BlockState> st(BlockState s) {
		return r -> s;
	}

	private static void foundationSquare(Builder b, int r, Function<RandomSource, BlockState> state) {
		for (int x = -r; x <= r; x++) {
			for (int z = -r; z <= r; z++) {
				b.foundation(x, -1, z, state, 14);
			}
		}
	}

	// ---------------------------------------------------------------- sky temple

	static void temple(Builder b, Palette p, boolean grand) {
		int r = grand ? 11 : 7;
		int h = grand ? 8 : 6;
		b.clearAbove(r + 1, 1, h + r + 4);
		foundationSquare(b, r, p.wall());
		b.fill(-r, 0, -r, r, 0, r, p.floor());
		for (int i = -r; i <= r; i++) {
			b.set(i, 0, -r, p.accent());
			b.set(i, 0, r, p.accent());
			b.set(-r, 0, i, p.accent());
			b.set(r, 0, i, p.accent());
		}
		// pillars around the edge, every 3 blocks
		int in = r - 1;
		for (int i = -in; i <= in; i += grand ? 4 : 3) {
			for (int[] xz : new int[][] {{i, -in}, {i, in}, {-in, i}, {in, i}}) {
				b.fill(xz[0], 1, xz[1], xz[0], h, xz[1], p.pillar());
				b.set(xz[0], h + 1, xz[1], p.accent());
			}
		}
		// stepped roof
		for (int k = 0; k <= in; k++) {
			int rr = in - k;
			int y = h + 1 + k / (grand ? 1 : 1);
			for (int i = -rr; i <= rr; i++) {
				b.set(i, y, -rr, p.roof());
				b.set(i, y, rr, p.roof());
				b.set(-rr, y, i, p.roof());
				b.set(rr, y, i, p.roof());
			}
			if (k == 1 || k == in - 1) {
				for (int i = -rr + 1; i <= rr - 1; i += 2) {
					b.set(i, y, -rr, p.glass());
					b.set(i, y, rr, p.glass());
				}
			}
		}
		b.set(0, h + 2 + in, 0, p.light());
		// dais with chest, rune floor and lamps
		b.fill(-2, 1, -2, 2, 1, 2, p.accent());
		b.set(0, 1, 0, p.rune());
		b.set(0, 0, 0, p.light());
		for (int[] d : new int[][] {{-3, 0}, {3, 0}, {0, -3}, {0, 3}}) {
			b.set(d[0], 0, d[1], p.rune());
		}
		b.chest(0, 2, 1, Direction.NORTH, "sky_temple");
		for (int[] c : new int[][] {{-in + 2, -in + 2}, {in - 2, -in + 2}, {-in + 2, in - 2}, {in - 2, in - 2}}) {
			b.set(c[0], 1, c[1], p.accent());
			b.set(c[0], 2, c[1], p.light());
		}
		if (grand) {
			b.chest(0, 2, -1, Direction.SOUTH, "sky_temple");
			b.set(-6, 1, 0, ModBlocks.TREE_RUNE_BLOCK.defaultBlockState());
			b.set(6, 1, 0, ModBlocks.STAR_RUNE_BLOCK.defaultBlockState());
		}
	}

	// ---------------------------------------------------------------- magic tower

	static void tower(Builder b, Palette p) {
		int top = 23;
		b.clearAbove(6, 1, top + 10);
		for (int x = -5; x <= 5; x++) {
			for (int z = -5; z <= 5; z++) {
				if (x * x + z * z <= 30) {
					b.foundation(x, -1, z, p.wall(), 14);
				}
			}
		}
		b.disc(0, 5.5, st(p.floor()));
		for (int y = 1; y <= top; y++) {
			b.ring(y, 3.2, 4.6, p.wall());
		}
		// pillars outside for a buttressed look
		for (int[] d : new int[][] {{5, 0}, {-5, 0}, {0, 5}, {0, -5}}) {
			b.fill(d[0], 1, d[1], d[0], 3, d[1], p.pillar());
		}
		b.set(0, 1, -5, Blocks.AIR.defaultBlockState());
		b.set(0, 2, -5, Blocks.AIR.defaultBlockState());
		b.air(0, 1, -4, 0, 2, -4);
		b.air(0, 1, -3, 0, 2, -3);
		for (int y : new int[] {4, 10, 17}) {
			b.set(4, y, 0, p.glass());
			b.set(-4, y, 0, p.glass());
			b.set(0, y, 4, p.glass());
			b.set(0, y + 1, 4, p.glass());
		}
		for (int y : new int[] {7, 14, 21}) {
			b.disc(y, 3.3, st(p.floor()));
		}
		b.ladder(3, 1, top, 0, Direction.WEST);
		b.set(4, top + 1, 0, p.wall().apply(b.random));
		// battlements
		for (int i = 0; i < 16; i++) {
			double a = i * Math.PI / 8;
			if (i % 2 == 0) {
				b.set((int) Math.round(Math.cos(a) * 4.2), top + 1, (int) Math.round(Math.sin(a) * 4.2), p.wall().apply(b.random));
			}
		}
		// pointed roof on four posts
		for (int[] d : new int[][] {{3, 3}, {-3, 3}, {3, -3}, {-3, -3}}) {
			b.fill(d[0] / 3 * 2, top + 1, d[1] / 3 * 2, d[0] / 3 * 2, top + 3, d[1] / 3 * 2, p.pillar());
		}
		double rad = 4.2;
		for (int k = 0; rad > 0.5; k++, rad -= 0.75) {
			b.ring(top + 4 + k, Math.max(0, rad - 1.3), rad, st(p.roof()));
		}
		b.set(0, top + 4 + 6, 0, p.accent());
		b.set(0, top + 3, 0, p.light());
		// ground floor library
		for (int i = 0; i < 16; i++) {
			double a = i * Math.PI / 8;
			int x = (int) Math.round(Math.cos(a) * 2.6);
			int z = (int) Math.round(Math.sin(a) * 2.6);
			if (z < -1 || (x == 3 && z == 0) || (x >= 2 && Math.abs(z) <= 0)) {
				continue;
			}
			b.set(x, 1, z, Blocks.BOOKSHELF.defaultBlockState());
			b.set(x, 2, z, Blocks.BOOKSHELF.defaultBlockState());
		}
		b.set(0, 1, 0, Blocks.ENCHANTING_TABLE.defaultBlockState());
		b.set(0, 6, 0, p.light());
		// middle floor: alchemy
		b.set(-2, 8, 0, Blocks.BREWING_STAND.defaultBlockState());
		b.set(-2, 8, 1, Blocks.CAULDRON.defaultBlockState());
		b.set(0, 8, 0, p.rune());
		b.set(0, 13, 0, p.light());
		// top floor: the wizard's chest
		b.chest(-2, 15, 0, Direction.EAST, "magic_tower");
		b.set(0, 15, -2, p.accent());
		b.set(0, 20, 0, p.light());
	}

	// ---------------------------------------------------------------- dungeon

	static void dungeon(Builder b, Palette p, EntityType<?> monster) {
		int fy = -13;
		b.fill(-6, fy - 1, -6, 6, fy + 7, 6, p.wall());
		b.air(-5, fy, -5, 5, fy + 5, 5);
		for (int[] c : new int[][] {{-4, -4}, {4, -4}, {-4, 4}, {4, 4}}) {
			b.fill(c[0], fy, c[1], c[0], fy + 5, c[1], p.pillar());
		}
		for (int i = -5; i <= 5; i++) {
			b.set(i, fy - 1, 0, p.accent());
			b.set(0, fy - 1, i, p.accent());
		}
		for (int[] c : new int[][] {{-2, -2}, {2, -2}, {-2, 2}, {2, 2}}) {
			b.set(c[0], fy + 6, c[1], p.light());
		}
		b.spawner(0, fy, 0, monster);
		b.chest(-5, fy, 0, Direction.EAST, "dungeon");
		b.chest(5, fy, 0, Direction.WEST, "dungeon");
		for (int i = 0; i < 8; i++) {
			int x = b.random.nextInt(9) - 4, z = b.random.nextInt(9) - 4;
			if (b.get(x, fy + 5, z).isAir()) {
				b.set(x, fy + 5, z, Blocks.COBWEB.defaultBlockState());
			}
		}
		// ladder shaft up to a small hut on the surface
		for (int y = fy; y <= 0; y++) {
			b.set(0, y, -7, p.wall().apply(b.random));
			b.set(-1, y, -6, p.wall().apply(b.random));
			b.set(1, y, -6, p.wall().apply(b.random));
		}
		b.ladder(0, fy, 3, -6, Direction.SOUTH);
		b.clearAbove(2, 1, 5);
		b.set(0, 1, -5, Blocks.AIR.defaultBlockState());
		b.walls(-1, 1, -7, 1, 3, -5, p.wall());
		b.air(0, 1, -5, 0, 2, -5);
		b.set(0, 1, -6, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH));
		b.fill(-2, 4, -8, 2, 4, -4, p.roof());
		b.set(0, 3, -4, p.light());
	}

	// ---------------------------------------------------------------- abandoned village

	static void village(Builder b, Palette p) {
		b.clearAbove(15, 1, 9);
		int[][] houses = {{-8, -7}, {8, -6}, {-7, 8}, {8, 8}};
		for (int i = 0; i < houses.length; i++) {
			house(b, p, houses[i][0], houses[i][1], i);
			// path to the well
			int x = houses[i][0], z = houses[i][1];
			int steps = Math.max(Math.abs(x), Math.abs(z));
			for (int s = 2; s < steps - 2; s++) {
				int px = x * s / steps, pz = z * s / steps;
				b.set(px, 0, pz, b.random.nextInt(4) == 0 ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.DIRT_PATH.defaultBlockState());
			}
		}
		// the well
		b.fill(-2, 0, -2, 2, 0, 2, p.wall());
		b.walls(-1, 1, -1, 1, 1, 1, p.wall());
		b.set(0, 0, 0, Blocks.WATER.defaultBlockState());
		b.set(0, -1, 0, Blocks.WATER.defaultBlockState());
		b.set(0, 1, 0, Blocks.WATER.defaultBlockState());
		for (int[] c : new int[][] {{-1, -1}, {1, -1}, {-1, 1}, {1, 1}}) {
			b.fill(c[0], 2, c[1], c[0], 3, c[1], ModBlocks.GLIMMERWOOD_FENCE.defaultBlockState());
		}
		b.fill(-1, 4, -1, 1, 4, 1, p.roof());
		b.set(0, 3, 0, p.light());
	}

	private static void house(Builder b, Palette p, int cx, int cz, int index) {
		for (int x = cx - 2; x <= cx + 2; x++) {
			for (int z = cz - 2; z <= cz + 2; z++) {
				b.foundation(x, -1, z, p.wall(), 12);
				b.set(x, 0, z, p.floor());
			}
		}
		Function<RandomSource, BlockState> crumbling = r -> r.nextFloat() < 0.15F ? Blocks.AIR.defaultBlockState() : p.wall().apply(r);
		b.walls(cx - 2, 1, cz - 2, cx + 2, 1, cz + 2, p.wall());
		b.walls(cx - 2, 2, cz - 2, cx + 2, 4, cz + 2, crumbling);
		for (int y = 1; y <= 4; y++) {
			for (int[] c : new int[][] {{-2, -2}, {2, -2}, {-2, 2}, {2, 2}}) {
				b.set(cx + c[0], y, cz + c[1], p.pillar());
			}
		}
		int doorZ = cz > 0 ? cz - 2 : cz + 2;
		b.air(cx, 1, doorZ, cx, 2, doorZ);
		b.set(cx + 2, 2, cz, p.glass());
		b.set(cx - 2, 2, cz, p.glass());
		for (int x = cx - 3; x <= cx + 3; x++) {
			for (int z = cz - 3; z <= cz + 3; z++) {
				if (b.random.nextFloat() > 0.2F) {
					b.set(x, 5, z, p.roof());
				}
			}
		}
		b.fill(cx - 1, 6, cz - 1, cx + 1, 6, cz + 1, p.roof());
		int backZ = cz > 0 ? cz + 1 : cz - 1;
		switch (index) {
			case 0 -> b.chest(cx - 1, 1, backZ, cz > 0 ? Direction.NORTH : Direction.SOUTH, "abandoned_village");
			case 1 -> b.set(cx - 1, 1, backZ, Blocks.CRAFTING_TABLE.defaultBlockState());
			case 2 -> {
				b.chest(cx + 1, 1, backZ, cz > 0 ? Direction.NORTH : Direction.SOUTH, "abandoned_village");
				b.set(cx - 1, 1, backZ, Blocks.FURNACE.defaultBlockState());
			}
			default -> b.set(cx, 1, backZ, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
		}
		b.set(cx, 4, cz, p.light());
		for (int i = 0; i < 3; i++) {
			int x = cx - 1 + b.random.nextInt(3), z = cz - 1 + b.random.nextInt(3);
			if (b.get(x, 3, z).isAir()) {
				b.set(x, 3, z, Blocks.COBWEB.defaultBlockState());
			}
		}
	}

	// ---------------------------------------------------------------- dragon nest

	static void nest(Builder b, DragonElement element, BlockState base) {
		BlockState nest = ModBlocks.DRAGON_NEST.defaultBlockState();
		BlockState bone = ModBlocks.DRAGON_BONE_BLOCK.defaultBlockState();
		BlockState scale = switch (element) {
			case FIRE -> ModBlocks.FIRE_SCALE_BLOCK.defaultBlockState();
			case ICE -> ModBlocks.ICE_SCALE_BLOCK.defaultBlockState();
			case LIGHTNING -> ModBlocks.LIGHTNING_SCALE_BLOCK.defaultBlockState();
			case WATER -> ModBlocks.WATER_SCALE_BLOCK.defaultBlockState();
		};
		b.clearAbove(7, 1, 8);
		for (int x = -7; x <= 7; x++) {
			for (int z = -7; z <= 7; z++) {
				if (x * x + z * z <= 49) {
					b.foundation(x, -1, z, st(base), 10);
				}
			}
		}
		b.disc(0, 6.5, st(nest));
		b.ring(1, 4.6, 6.6, st(nest));
		b.ring(2, 5.6, 6.6, st(nest));
		for (int i = 0; i < 5; i++) {
			double a = b.random.nextDouble() * Math.PI * 2;
			int x = (int) Math.round(Math.cos(a) * 5.5), z = (int) Math.round(Math.sin(a) * 5.5);
			b.fill(x, 2, z, x, 3 + b.random.nextInt(2), z, bone);
		}
		for (int i = 0; i < 6; i++) {
			b.set(b.random.nextInt(7) - 3, 0, b.random.nextInt(7) - 3, scale);
		}
		BlockState egg = ModDragons.EGG_BLOCKS.get(element).defaultBlockState();
		b.set(0, 1, 0, egg);
		if (b.random.nextFloat() < 0.35F) {
			b.set(1, 1, 1, egg);
		}
		b.chest(-3, 1, 2, Direction.EAST, "dragon_nest");
	}

	// ---------------------------------------------------------------- treasure chamber

	static void treasure(Builder b, Palette p) {
		BlockState gold = Blocks.GOLD_BLOCK.defaultBlockState();
		BlockState chiseled = ModBlocks.CHISELED_SUNSTONE.defaultBlockState();
		b.fill(-4, -6, -4, 4, 1, 4, r -> r.nextInt(6) == 0 ? gold : chiseled);
		b.air(-3, -5, -3, 3, 0, 3);
		b.fill(-3, -6, -3, 3, -6, 3, ModBlocks.SUNSTONE_BRICKS.defaultBlockState());
		b.fill(-1, 1, -1, 1, 1, 1, p.glass());
		b.set(0, -5, 0, ModBlocks.CELESTIUM_BLOCK.defaultBlockState());
		b.set(0, -4, 0, ModBlocks.ARCANE_LAMP.defaultBlockState());
		for (int[] c : new int[][] {{-3, -3}, {3, -3}, {-3, 3}}) {
			b.chest(c[0], -5, c[1], c[1] < 0 ? Direction.SOUTH : Direction.NORTH, "treasure_chamber");
		}
		b.ladder(2, -5, 1, 3, Direction.NORTH);
		for (int[] c : new int[][] {{-3, 0}, {3, 0}}) {
			b.set(c[0], -3, c[1], ModBlocks.SUN_RUNE_BLOCK.defaultBlockState());
		}
	}

	// ---------------------------------------------------------------- boss arena

	static void arena(Builder b, SkyRegion region, double roll) {
		Palette p = Palette.of(region);
		String sigil = switch (region) {
			case EMBER_ISLES -> "inferno";
			case FROST_ISLES -> "glacier";
			case STORM_SPIRES -> "tempest";
			case CASCADE_ISLES -> "abyss";
			case CRYSTAL_ISLES, GLIMMERWOOD -> "crystal";
			case SHADOW_WILDS, RUINED_EXPANSE, HEARTLAND -> "shadow";
			case DRAGON_PEAKS -> new String[] {"inferno", "glacier", "tempest", "abyss"}[(int) (roll * 4)];
		};
		b.clearAbove(16, 1, 14);
		for (int x = -16; x <= 16; x++) {
			for (int z = -16; z <= 16; z++) {
				double d = Math.sqrt(x * x + z * z);
				if (d > 16.4) {
					continue;
				}
				BlockState s = d < 2.5 ? p.accent() : (d >= 5 && d < 6) || (d >= 11 && d < 12) ? p.rune()
					: (Math.abs(x) == Math.abs(z) && d < 15) ? p.accent() : p.floor();
				b.set(x, 0, z, s);
			}
		}
		for (int i = 0; i < 8; i++) {
			double a = i * Math.PI / 4;
			int x = (int) Math.round(Math.cos(a) * 14.5), z = (int) Math.round(Math.sin(a) * 14.5);
			b.fill(x, 1, z, x, 7, z, p.pillar());
			b.set(x, 8, z, p.light());
		}
		b.set(0, 1, 0, ModBosses.ANCIENT_ALTAR.defaultBlockState());
		b.chest(0, 1, -4, Direction.SOUTH, "arena_" + sigil);
	}
}
