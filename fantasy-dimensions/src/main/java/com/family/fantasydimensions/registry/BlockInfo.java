package com.family.fantasydimensions.registry;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Metadata recorded for every block when it is registered. The data generator reads this
 * so that block models, loot tables, mining tags and English names all come from one place.
 */
public final class BlockInfo {
	/** How the block's model and blockstate are generated. */
	public enum Model {
		CUBE, COLUMN, LOG, WOOD, STAIRS, SLAB, WALL, FENCE, FENCE_GATE, PANE, CROSS, LEAVES,
		CLUSTER, HANGING_CRYSTAL, GRASS, ORIENTABLE, CUSTOM, TRANSLUCENT_CUBE, LANTERN, EGG, LAMP
	}

	/** What the block drops. */
	public enum Drop { SELF, ITEM, ITEM_FORTUNE, SILK_ONLY, SLAB, LEAVES, NONE, CUSTOM }

	/** Mining tool + minimum tier. */
	public enum Tool { PICKAXE, AXE, SHOVEL, HOE, NONE }

	public enum Tier { NONE, STONE, IRON, DIAMOND }

	public final Block block;
	public final String id;
	public final String name;
	public Model model = Model.CUBE;
	public Drop drop = Drop.SELF;
	public Tool tool = Tool.PICKAXE;
	public Tier tier = Tier.NONE;
	public @Nullable Supplier<Block> base;          // stairs/slab/wall/fence source
	public @Nullable Supplier<Item> dropItem;       // for ITEM drops
	public int dropMin = 1, dropMax = 1;
	public @Nullable Supplier<Block> leavesSapling;
	public final List<String> tags = new ArrayList<>(); // extra block tags, e.g. "minecraft:logs"
	public boolean hasItem = true;

	private static final Map<Block, BlockInfo> ALL = new LinkedHashMap<>();

	BlockInfo(Block block, String id, String name) {
		this.block = block;
		this.id = id;
		this.name = name;
		ALL.put(block, this);
	}

	public static Iterable<BlockInfo> all() {
		return ALL.values();
	}

	public static BlockInfo of(Block block) {
		return ALL.get(block);
	}

	public BlockInfo model(Model m) { this.model = m; return this; }
	public BlockInfo drop(Drop d) { this.drop = d; return this; }
	public BlockInfo tool(Tool t) { this.tool = t; return this; }
	public BlockInfo tier(Tier t) { this.tier = t; return this; }
	public BlockInfo base(Supplier<Block> b) { this.base = b; return this; }
	public BlockInfo tag(String t) { this.tags.add(t); return this; }
	public BlockInfo noItem() { this.hasItem = false; return this; }

	public BlockInfo dropsItem(Supplier<Item> item, int min, int max, boolean fortune) {
		this.drop = fortune ? Drop.ITEM_FORTUNE : Drop.ITEM;
		this.dropItem = item;
		this.dropMin = min;
		this.dropMax = max;
		return this;
	}

	public BlockInfo sapling(Supplier<Block> sapling) {
		this.drop = Drop.LEAVES;
		this.leavesSapling = sapling;
		return this;
	}
}
