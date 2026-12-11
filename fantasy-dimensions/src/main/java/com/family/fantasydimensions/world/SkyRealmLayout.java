package com.family.fantasydimensions.world;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import org.jspecify.annotations.Nullable;

/**
 * The single source of truth for the shape of the Sky Realm. Both the chunk generator (terrain) and
 * the biome source (regions) ask this class, so a biome always matches the island it sits on.
 *
 * <ul>
 *   <li>A giant central island (the Heartland) at the origin.</li>
 *   <li>Large regions (Voronoi cells) around it, each with its own type.</li>
 *   <li>Each region is filled with floating islands on a 72-block grid.</li>
 *   <li>The middle of every outer region holds a large flat arena island for that region's boss.</li>
 *   <li>Rare tiny secret islands drift high above everything (Hidden Isles).</li>
 * </ul>
 */
public final class SkyRealmLayout {
	public static final int CENTRAL_RADIUS = 172;
	public static final int CENTRAL_TOP = 116;
	public static final int HEARTLAND_ZONE = 280;
	public static final int REGION_CELL = 512;
	public static final int ISLAND_CELL = 72;
	public static final int ARENA_RADIUS = 44;
	public static final int ARENA_CLEARANCE = 92;
	public static final int HIDDEN_CELL = 288;
	public static final int HIDDEN_MIN_Y = 196;
	public static final int NO_TERRAIN = Integer.MIN_VALUE;

	private final long seed;
	private final SimplexNoise edgeNoise;
	private final SimplexNoise hillNoise;
	private final SimplexNoise underNoise;
	private final SimplexNoise caveNoise;
	private final SimplexNoise caveDetailNoise;
	private final SimplexNoise borderNoise;

	public SkyRealmLayout(long seed) {
		this.seed = seed;
		RandomSource r = new LegacyRandomSource(seed ^ 0x5EEDF00DL);
		this.edgeNoise = new SimplexNoise(r);
		this.hillNoise = new SimplexNoise(r);
		this.underNoise = new SimplexNoise(r);
		this.caveNoise = new SimplexNoise(r);
		this.caveDetailNoise = new SimplexNoise(r);
		this.borderNoise = new SimplexNoise(r);
	}

	public long seed() {
		return seed;
	}

	// ------------------------------------------------------------------ hashing

	private long hash(int x, int z, long salt) {
		long h = seed ^ salt * 0x9E3779B97F4A7C15L;
		h ^= (long) x * 0x632BE59BD9B4E019L;
		h = Long.rotateLeft(h, 29) * 0xC2B2AE3D27D4EB4FL;
		h ^= (long) z * 0x85EBCA77C2B2AE63L;
		h ^= h >>> 31;
		h *= 0xBF58476D1CE4E5B9L;
		h ^= h >>> 27;
		return h;
	}

	private double unit(int x, int z, long salt) {
		return (hash(x, z, salt) >>> 11) * 0x1.0p-53;
	}

	// ------------------------------------------------------------------ regions

	/** A region cell: its jittered center (where the boss arena is) and its type. */
	public record RegionCell(int cellX, int cellZ, int centerX, int centerZ, SkyRegion region) {}

	public RegionCell regionCell(int cellX, int cellZ) {
		int cx = cellX * REGION_CELL + 96 + (int) (unit(cellX, cellZ, 11) * (REGION_CELL - 192));
		int cz = cellZ * REGION_CELL + 96 + (int) (unit(cellX, cellZ, 12) * (REGION_CELL - 192));
		// Keep neighbouring cells from repeating too often: mix in the cell coordinates.
		int idx = (int) (unit(cellX, cellZ, 13) * SkyRegion.OUTER.length);
		return new RegionCell(cellX, cellZ, cx, cz, SkyRegion.OUTER[idx]);
	}

	/** The outer region cell whose center is nearest to (x, z), ignoring the Heartland. */
	public RegionCell nearestRegionCell(int x, int z) {
		// Warp the lookup a little so region borders are wavy instead of straight lines.
		double wx = x + borderNoise.getValue(x / 160.0, z / 160.0) * 60;
		double wz = z + borderNoise.getValue(z / 160.0 + 100, x / 160.0) * 60;
		int gx = Mth.floor(wx / REGION_CELL);
		int gz = Mth.floor(wz / REGION_CELL);
		RegionCell best = null;
		double bestDist = Double.MAX_VALUE;
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				RegionCell cell = regionCell(gx + dx, gz + dz);
				double ddx = cell.centerX - wx, ddz = cell.centerZ - wz;
				double dist = ddx * ddx + ddz * ddz;
				if (dist < bestDist) {
					bestDist = dist;
					best = cell;
				}
			}
		}
		return best;
	}

	public boolean inHeartlandZone(int x, int z) {
		double warp = borderNoise.getValue(x / 90.0, z / 90.0) * 30;
		double r = HEARTLAND_ZONE + warp;
		return (double) x * x + (double) z * z < r * r;
	}

	public SkyRegion regionAt(int x, int z) {
		return inHeartlandZone(x, z) ? SkyRegion.HEARTLAND : nearestRegionCell(x, z).region();
	}

	// ------------------------------------------------------------------ islands

	/** A single floating island. */
	public record Island(int x, int z, int radius, int top, double thickness, int hills, int peak,
			SkyRegion region, boolean lake, boolean caves, double spillAngle, boolean arena) {}

	public @Nullable Island islandInCell(int cellX, int cellZ) {
		double presence = unit(cellX, cellZ, 21);
		int margin = 6;
		int ix = cellX * ISLAND_CELL + margin + (int) (unit(cellX, cellZ, 22) * (ISLAND_CELL - 2 * margin));
		int iz = cellZ * ISLAND_CELL + margin + (int) (unit(cellX, cellZ, 23) * (ISLAND_CELL - 2 * margin));
		// The central island owns the middle of the world.
		double distOrigin = Math.sqrt((double) ix * ix + (double) iz * iz);
		if (distOrigin < CENTRAL_RADIUS + 44) {
			return null;
		}
		SkyRegion region = regionAt(ix, iz);
		if (region != SkyRegion.HEARTLAND) {
			RegionCell cell = nearestRegionCell(ix, iz);
			double ax = ix - cell.centerX(), az = iz - cell.centerZ();
			if (ax * ax + az * az < (double) ARENA_CLEARANCE * ARENA_CLEARANCE) {
				return null; // keep the sky clear around the boss arena
			}
		}
		if (presence > 0.78) {
			return null;
		}
		int radius = region.minRadius + (int) (unit(cellX, cellZ, 24) * (region.maxRadius - region.minRadius + 1));
		int top = region.baseTop + (int) ((unit(cellX, cellZ, 25) * 2 - 1) * region.topVariation);
		double thickness = radius * region.thickness * (0.8 + 0.4 * unit(cellX, cellZ, 26));
		boolean lake = unit(cellX, cellZ, 27) < region.lakeChance && radius >= 16;
		boolean caves = unit(cellX, cellZ, 28) < region.caveChance && thickness > 18;
		int peak = region.peak > 0 ? (int) (region.peak * (0.5 + 0.5 * unit(cellX, cellZ, 29))) : 0;
		double spill = unit(cellX, cellZ, 30) * Math.PI * 2;
		return new Island(ix, iz, radius, top, thickness, region.hills, lake ? 0 : peak, region, lake, caves, spill, false);
	}

	private static final Island CENTRAL = new Island(0, 0, CENTRAL_RADIUS, CENTRAL_TOP, CENTRAL_RADIUS * 0.55, 9, 0,
		SkyRegion.HEARTLAND, false, true, 0, false);

	public Island arenaIsland(RegionCell cell) {
		return new Island(cell.centerX(), cell.centerZ(), ARENA_RADIUS, cell.region().baseTop + 8, 46, 0, 0,
			cell.region(), false, false, 0, true);
	}

	/** Returns the boss arena island for the outer region nearest to (x, z). */
	public @Nullable Island arenaNear(int x, int z) {
		if (inHeartlandZone(x, z)) {
			return null;
		}
		return arenaIsland(nearestRegionCell(x, z));
	}

	public @Nullable Island hiddenIsland(int cellX, int cellZ) {
		if (unit(cellX, cellZ, 41) > 0.42) {
			return null;
		}
		int ix = cellX * HIDDEN_CELL + 40 + (int) (unit(cellX, cellZ, 42) * (HIDDEN_CELL - 80));
		int iz = cellZ * HIDDEN_CELL + 40 + (int) (unit(cellX, cellZ, 43) * (HIDDEN_CELL - 80));
		int radius = 7 + (int) (unit(cellX, cellZ, 44) * 6);
		int top = 208 + (int) (unit(cellX, cellZ, 45) * 26);
		return new Island(ix, iz, radius, top, radius * 1.3, 2, 0, SkyRegion.HEARTLAND, false, false, 0, false);
	}

	/** Where a structure can go: an island, a boss arena or a hidden island, by its center. */
	public enum SiteKind { ISLAND, ARENA, HIDDEN, CENTRAL }

	public record Site(Island island, SiteKind kind) {}

	/**
	 * Every island whose center lies inside the 16x16 chunk starting at (minX, minZ). Each island is
	 * decorated exactly once, by the chunk that holds its center.
	 */
	public java.util.List<Site> sitesCenteredIn(int minX, int minZ) {
		java.util.List<Site> out = new java.util.ArrayList<>();
		int maxX = minX + 15, maxZ = minZ + 15;
		for (int gx = Mth.floor((double) minX / ISLAND_CELL); gx <= Mth.floor((double) maxX / ISLAND_CELL); gx++) {
			for (int gz = Mth.floor((double) minZ / ISLAND_CELL); gz <= Mth.floor((double) maxZ / ISLAND_CELL); gz++) {
				Island is = islandInCell(gx, gz);
				if (is != null && inside(is, minX, minZ)) {
					out.add(new Site(is, SiteKind.ISLAND));
				}
			}
		}
		for (int gx = Mth.floor((double) minX / HIDDEN_CELL); gx <= Mth.floor((double) maxX / HIDDEN_CELL); gx++) {
			for (int gz = Mth.floor((double) minZ / HIDDEN_CELL); gz <= Mth.floor((double) maxZ / HIDDEN_CELL); gz++) {
				Island is = hiddenIsland(gx, gz);
				if (is != null && inside(is, minX, minZ)) {
					out.add(new Site(is, SiteKind.HIDDEN));
				}
			}
		}
		for (int gx = Mth.floor((double) minX / REGION_CELL); gx <= Mth.floor((double) maxX / REGION_CELL); gx++) {
			for (int gz = Mth.floor((double) minZ / REGION_CELL); gz <= Mth.floor((double) maxZ / REGION_CELL); gz++) {
				RegionCell cell = regionCell(gx, gz);
				if (cell.centerX() >= minX && cell.centerX() <= maxX && cell.centerZ() >= minZ && cell.centerZ() <= maxZ
					&& !inHeartlandZone(cell.centerX(), cell.centerZ()) && nearestRegionCell(cell.centerX(), cell.centerZ()).equals(cell)) {
					out.add(new Site(arenaIsland(cell), SiteKind.ARENA));
				}
			}
		}
		return out;
	}

	private static boolean inside(Island is, int minX, int minZ) {
		return is.x() >= minX && is.x() < minX + 16 && is.z() >= minZ && is.z() < minZ + 16;
	}

	/** Deterministic per-position random number in [0, 1). */
	public double siteRandom(int x, int z, long salt) {
		return unit(x, z, salt);
	}

	// ------------------------------------------------------------------ columns

	/** Terrain of one x/z column. */
	public static final class Column {
		public int top = NO_TERRAIN;       // highest solid block (inclusive)
		public int bottom = NO_TERRAIN;    // lowest solid block (inclusive)
		public int water = NO_TERRAIN;     // water surface (inclusive), or NO_TERRAIN
		public boolean caves;
		public boolean arena;
		public SkyRegion region = SkyRegion.HEARTLAND;
		public int hiddenTop = NO_TERRAIN;
		public int hiddenBottom = NO_TERRAIN;
		public double edge = 1;            // 0 = island middle, 1 = island rim

		public boolean hasTerrain() {
			return top != NO_TERRAIN;
		}

		public int highest() {
			return hiddenTop != NO_TERRAIN ? hiddenTop : Math.max(top, water);
		}
	}

	public Column column(int x, int z) {
		Column col = new Column();
		col.region = regionAt(x, z);

		double distOrigin = Math.sqrt((double) x * x + (double) z * z);
		if (distOrigin < CENTRAL_RADIUS * 1.4) {
			apply(col, CENTRAL, x, z);
		}
		if (col.region != SkyRegion.HEARTLAND) {
			Island arena = arenaIsland(nearestRegionCell(x, z));
			apply(col, arena, x, z);
		}
		int gx = Mth.floor((double) x / ISLAND_CELL);
		int gz = Mth.floor((double) z / ISLAND_CELL);
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				Island island = islandInCell(gx + dx, gz + dz);
				if (island != null) {
					apply(col, island, x, z);
				}
			}
		}
		int hx = Mth.floor((double) x / HIDDEN_CELL);
		int hz = Mth.floor((double) z / HIDDEN_CELL);
		Island hidden = hiddenIsland(hx, hz);
		if (hidden != null) {
			double dist = Math.hypot(x - hidden.x(), z - hidden.z());
			double rEff = hidden.radius() * (0.8 + 0.25 * edgeNoise.getValue(x / 14.0, z / 14.0));
			double d = dist / rEff;
			if (d < 1) {
				col.hiddenTop = hidden.top() + (int) Math.round(2 * (1 - d * d) - 2 * d * d * d);
				col.hiddenBottom = hidden.top() - (int) Math.round(hidden.thickness() * Math.pow(1 - d, 0.7)
					* (0.7 + 0.4 * underNoise.getValue(x / 6.0, z / 6.0))) - 1;
			}
		}
		return col;
	}

	private void apply(Column col, Island is, int x, int z) {
		double dx = x - is.x(), dz = z - is.z();
		double dist = Math.sqrt(dx * dx + dz * dz);
		if (dist > is.radius() * 1.4) {
			return;
		}
		double edgeWobble = is.arena() ? 0.08 : 0.32;
		double rEff = is.radius() * (1.0 - edgeWobble / 2 + edgeWobble * edgeNoise.getValue(x / 30.0, z / 30.0));
		double d = dist / rEff;
		if (d >= 1) {
			return;
		}
		double d2 = d * d;
		double hills = is.hills() * hillNoise.getValue(x / 42.0, z / 42.0) * (1 - d2);
		if (is.lake()) {
			hills = Math.abs(hills) * d; // lake islands rise gently towards their rim
		}
		double rim = 5 * d2 * d2;
		double peak = 0;
		if (is.peak() > 0) {
			double p = Math.max(0, 1 - d * 2.4);
			peak = is.peak() * Math.pow(p, 1.4) * (0.75 + 0.25 * hillNoise.getValue(x / 9.0, z / 9.0));
		}
		int top = (int) Math.round(is.top() + hills - rim + peak);
		double underShape = Math.pow(1 - d, 0.65) * (0.72 + 0.38 * underNoise.getValue(x / 11.0, z / 11.0));
		double spikes = Math.max(0, underNoise.getValue(x / 4.5, z / 4.5)) * 12 * (1 - d);
		int bottom = (int) Math.round(is.top() - 2 - is.thickness() * underShape - spikes);

		int water = NO_TERRAIN;
		if (is.lake()) {
			double lakeR = 0.5;
			int waterLevel = is.top() - 1;
			double angle = Math.atan2(dz, dx);
			double angleDiff = Math.abs(Mth.wrapDegrees((angle - is.spillAngle()) * Mth.RAD_TO_DEG));
			if (d < lakeR) {
				int bed = waterLevel - 1 - (int) Math.round(6 * (1 - (d / lakeR) * (d / lakeR)));
				top = Math.min(top, bed);
				water = waterLevel;
			} else if (angleDiff < 5 + 3 * (1 - d)) {
				// a channel from the lake to the island rim: the waterfall spills over the edge here
				top = Math.min(top, waterLevel - 1);
				water = waterLevel;
			} else if (d < 0.86) {
				top = Math.max(top, waterLevel + 1);
			}
		}

		if (!col.hasTerrain()) {
			col.top = top;
			col.bottom = bottom;
			col.water = water;
			col.caves = is.caves();
			col.arena = is.arena();
			col.edge = d;
		} else {
			if (top > col.top) {
				col.top = top;
				col.water = water;
				col.edge = Math.min(col.edge, d);
			}
			col.bottom = Math.min(col.bottom, bottom);
			col.caves |= is.caves();
			col.arena |= is.arena();
		}
		if (col.water != NO_TERRAIN && col.water <= col.top) {
			col.water = NO_TERRAIN;
		}
	}

	/** True if the block at (x, y, z) inside an island should be hollowed out as cave. */
	public boolean isCave(Column col, int x, int y, int z) {
		if (!col.caves || y > col.top - 7 || y < col.bottom + 5) {
			return false;
		}
		boolean crystal = col.region == SkyRegion.CRYSTAL_ISLES;
		double n = caveNoise.getValue(x / 26.0, y / 15.0, z / 26.0) + 0.3 * caveDetailNoise.getValue(x / 9.0, y / 9.0, z / 9.0);
		return n > (crystal ? 0.28 : 0.52);
	}

	public boolean isCrystalCavern(int x, int y, int z) {
		if (regionAt(x, z) != SkyRegion.CRYSTAL_ISLES) {
			return false;
		}
		Column col = column(x, z);
		return col.hasTerrain() && y < col.top - 6 && y > col.bottom;
	}

	public boolean isHiddenIsland(int x, int y, int z) {
		if (y < HIDDEN_MIN_Y) {
			return false;
		}
		Island hidden = hiddenIsland(Mth.floor((double) x / HIDDEN_CELL), Mth.floor((double) z / HIDDEN_CELL));
		return hidden != null && Math.hypot(x - hidden.x(), z - hidden.z()) < hidden.radius() + 8;
	}
}
