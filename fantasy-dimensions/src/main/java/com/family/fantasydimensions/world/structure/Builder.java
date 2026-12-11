package com.family.fantasydimensions.world.structure;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;

/** Small helper for building structures in world generation, relative to an origin on the floor. */
public final class Builder {
	private static final int FLAGS = 2;

	final WorldGenLevel level;
	final BlockPos origin;
	final RandomSource random;

	Builder(WorldGenLevel level, BlockPos origin, RandomSource random) {
		this.level = level;
		this.origin = origin;
		this.random = random;
	}

	BlockPos at(int dx, int dy, int dz) {
		return origin.offset(dx, dy, dz);
	}

	void set(int dx, int dy, int dz, BlockState state) {
		level.setBlock(at(dx, dy, dz), state, FLAGS);
	}

	void set(int dx, int dy, int dz, Function<RandomSource, BlockState> state) {
		set(dx, dy, dz, state.apply(random));
	}

	BlockState get(int dx, int dy, int dz) {
		return level.getBlockState(at(dx, dy, dz));
	}

	void fill(int x0, int y0, int z0, int x1, int y1, int z1, Function<RandomSource, BlockState> state) {
		for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
			for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++) {
				for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
					set(x, y, z, state);
				}
			}
		}
	}

	void fill(int x0, int y0, int z0, int x1, int y1, int z1, BlockState state) {
		fill(x0, y0, z0, x1, y1, z1, r -> state);
	}

	void air(int x0, int y0, int z0, int x1, int y1, int z1) {
		fill(x0, y0, z0, x1, y1, z1, Blocks.AIR.defaultBlockState());
	}

	/** Hollow box: walls (and optionally floor/ceiling) of a cuboid. */
	void walls(int x0, int y0, int z0, int x1, int y1, int z1, Function<RandomSource, BlockState> state) {
		for (int y = y0; y <= y1; y++) {
			for (int x = x0; x <= x1; x++) {
				set(x, y, z0, state);
				set(x, y, z1, state);
			}
			for (int z = z0; z <= z1; z++) {
				set(x0, y, z, state);
				set(x1, y, z, state);
			}
		}
	}

	/** Extends a column downwards from dy until it meets solid ground (at most {@code max} blocks). */
	void foundation(int dx, int dy, int dz, Function<RandomSource, BlockState> state, int max) {
		for (int i = 0; i < max; i++) {
			BlockState here = get(dx, dy - i, dz);
			if (i > 0 && here.isSolidRender()) {
				return;
			}
			set(dx, dy - i, dz, state);
		}
	}

	/** Clears terrain above the floor inside a square footprint so the structure sits on flat ground. */
	void clearAbove(int r, int fromY, int height) {
		for (int x = -r; x <= r; x++) {
			for (int z = -r; z <= r; z++) {
				for (int y = fromY; y <= fromY + height; y++) {
					if (!get(x, y, z).isAir()) {
						set(x, y, z, Blocks.AIR.defaultBlockState());
					}
				}
			}
		}
	}

	void disc(int dy, double radius, Function<RandomSource, BlockState> state) {
		int r = (int) Math.ceil(radius);
		for (int x = -r; x <= r; x++) {
			for (int z = -r; z <= r; z++) {
				if (x * x + z * z <= radius * radius) {
					set(x, dy, z, state);
				}
			}
		}
	}

	void ring(int dy, double inner, double outer, Function<RandomSource, BlockState> state) {
		int r = (int) Math.ceil(outer);
		for (int x = -r; x <= r; x++) {
			for (int z = -r; z <= r; z++) {
				double d = x * x + z * z;
				if (d <= outer * outer && d > inner * inner) {
					set(x, dy, z, state);
				}
			}
		}
	}

	void chest(int dx, int dy, int dz, Direction facing, String lootTable) {
		BlockPos pos = at(dx, dy, dz);
		level.setBlock(pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing), FLAGS);
		ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE,
			com.family.fantasydimensions.FantasyDimensions.id("chests/" + lootTable));
		RandomizableContainer.setBlockEntityLootTable(level, random, pos, key);
	}

	void spawner(int dx, int dy, int dz, EntityType<?> type) {
		BlockPos pos = at(dx, dy, dz);
		level.setBlock(pos, Blocks.SPAWNER.defaultBlockState(), FLAGS);
		if (level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner) {
			spawner.setEntityId(type, random);
		}
	}

	void ladder(int dx, int y0, int y1, int dz, Direction facing) {
		for (int y = y0; y <= y1; y++) {
			set(dx, y, dz, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, facing));
		}
	}
}
