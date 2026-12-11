package com.family.fantasydimensions.registry;

import com.family.fantasydimensions.FantasyDimensions;
import com.family.fantasydimensions.block.CrystalColor;
import com.family.fantasydimensions.block.GlowCrystalBlock;
import com.family.fantasydimensions.block.HangingCrystalBlock;
import com.family.fantasydimensions.block.LumiLanternBlock;
import com.family.fantasydimensions.block.SkyGatewayBlock;
import com.family.fantasydimensions.block.SkyPlantBlock;
import com.family.fantasydimensions.world.ModTreeGrowers;
import net.fabricmc.fabric.api.object.builder.v1.block.type.BlockSetTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.block.type.WoodTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

import static com.family.fantasydimensions.registry.BlockInfo.Model;
import static com.family.fantasydimensions.registry.BlockInfo.Tier;
import static com.family.fantasydimensions.registry.BlockInfo.Tool;

public final class ModBlocks {
	private ModBlocks() {}

	public static final BlockSetType LUMIBLOSSOM_SET = BlockSetTypeBuilder.copyOf(BlockSetType.CHERRY).register(FantasyDimensions.id("lumiblossom"));
	public static final WoodType LUMIBLOSSOM_WOOD_TYPE = WoodTypeBuilder.copyOf(WoodType.CHERRY).register(FantasyDimensions.id("lumiblossom"), LUMIBLOSSOM_SET);
	public static final BlockSetType GLIMMERWOOD_SET = BlockSetTypeBuilder.copyOf(BlockSetType.OAK).register(FantasyDimensions.id("glimmerwood"));
	public static final WoodType GLIMMERWOOD_WOOD_TYPE = WoodTypeBuilder.copyOf(WoodType.OAK).register(FantasyDimensions.id("glimmerwood"), GLIMMERWOOD_SET);

	// ---------------------------------------------------------------- terrain
	public static final Block SKYSTONE = stone("skystone", "Skystone", MapColor.COLOR_LIGHT_BLUE, 1.5f);
	public static final Block COBBLED_SKYSTONE = stone("cobbled_skystone", "Cobbled Skystone", MapColor.COLOR_LIGHT_BLUE, 2.0f);
	public static final Block POLISHED_SKYSTONE = stone("polished_skystone", "Polished Skystone", MapColor.COLOR_LIGHT_BLUE, 1.5f);
	public static final Block SKYSTONE_BRICKS = stone("skystone_bricks", "Skystone Bricks", MapColor.COLOR_LIGHT_BLUE, 1.5f);
	public static final Block SKYSTONE_BRICK_STAIRS = stairs("skystone_brick_stairs", "Skystone Brick Stairs", SKYSTONE_BRICKS);
	public static final Block SKYSTONE_BRICK_SLAB = slab("skystone_brick_slab", "Skystone Brick Slab", SKYSTONE_BRICKS);
	public static final Block SKYSTONE_BRICK_WALL = wall("skystone_brick_wall", "Skystone Brick Wall", SKYSTONE_BRICKS);

	public static final Block SKY_DIRT = register("sky_dirt", "Sky Dirt", Block::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.5f).sound(SoundType.GRAVEL))
		.tool(Tool.SHOVEL).tag("minecraft:dirt").tag("minecraft:supports_vegetation").block;
	public static final Block SKY_GRASS_BLOCK = register("sky_grass_block", "Sky Grass Block", Block::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(0.6f).sound(SoundType.GRASS))
		.model(Model.GRASS).tool(Tool.SHOVEL).tag("minecraft:dirt").tag("minecraft:supports_vegetation").block;
	public static final Block SHADOW_SOIL = register("shadow_soil", "Shadow Soil", Block::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.6f).sound(SoundType.SOUL_SOIL))
		.tool(Tool.SHOVEL).tag("minecraft:dirt").tag("minecraft:supports_vegetation").block;
	public static final Block DUSK_GRASS_BLOCK = register("dusk_grass_block", "Dusk Grass Block", Block::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(0.6f).sound(SoundType.NYLIUM))
		.model(Model.GRASS).tool(Tool.SHOVEL).tag("minecraft:dirt").tag("minecraft:supports_vegetation").block;
	public static final Block SHADOWSTONE = stone("shadowstone", "Shadowstone", MapColor.COLOR_BLACK, 2.0f);
	public static final Block RIMESTONE = stone("rimestone", "Rimestone", MapColor.ICE, 1.5f);
	public static final Block EMBERSTONE = register("emberstone", "Emberstone", Block::new,
		stoneProps(MapColor.NETHER, 1.8f).lightLevel(s -> 4)).tier(Tier.NONE).block;
	public static final Block STORMSTONE = stone("stormstone", "Stormstone", MapColor.COLOR_GRAY, 2.0f);

	// ------------------------------------------------- temple building blocks (ref. image 4)
	public static final Block SUNSTONE = stone("sunstone", "Sunstone", MapColor.SAND, 1.2f);
	public static final Block SUNSTONE_BRICKS = stone("sunstone_bricks", "Sunstone Bricks", MapColor.SAND, 1.2f);
	public static final Block SUNSTONE_BRICK_STAIRS = stairs("sunstone_brick_stairs", "Sunstone Brick Stairs", SUNSTONE_BRICKS);
	public static final Block SUNSTONE_BRICK_SLAB = slab("sunstone_brick_slab", "Sunstone Brick Slab", SUNSTONE_BRICKS);
	public static final Block SUNSTONE_BRICK_WALL = wall("sunstone_brick_wall", "Sunstone Brick Wall", SUNSTONE_BRICKS);
	public static final Block SUNSTONE_PILLAR = register("sunstone_pillar", "Sunstone Pillar", RotatedPillarBlock::new,
		stoneProps(MapColor.SAND, 1.2f)).model(Model.LOG).block;
	public static final Block CHISELED_SUNSTONE = stone("chiseled_sunstone", "Chiseled Sunstone", MapColor.SAND, 1.2f);
	public static final Block VERDANT_TILES = stone("verdant_tiles", "Verdant Tiles", MapColor.COLOR_GREEN, 1.5f);
	public static final Block VERDANT_TILE_STAIRS = stairs("verdant_tile_stairs", "Verdant Tile Stairs", VERDANT_TILES);
	public static final Block VERDANT_TILE_SLAB = slab("verdant_tile_slab", "Verdant Tile Slab", VERDANT_TILES);
	public static final Block RUINED_BRICKS = stone("ruined_bricks", "Ruined Bricks", MapColor.STONE, 2.0f);
	public static final Block CRACKED_RUINED_BRICKS = stone("cracked_ruined_bricks", "Cracked Ruined Bricks", MapColor.STONE, 2.0f);
	public static final Block MOSSY_RUINED_BRICKS = stone("mossy_ruined_bricks", "Mossy Ruined Bricks", MapColor.STONE, 2.0f);
	public static final Block RUINED_BRICK_STAIRS = stairs("ruined_brick_stairs", "Ruined Brick Stairs", RUINED_BRICKS);
	public static final Block RUINED_BRICK_SLAB = slab("ruined_brick_slab", "Ruined Brick Slab", RUINED_BRICKS);
	public static final Block RUINED_BRICK_WALL = wall("ruined_brick_wall", "Ruined Brick Wall", RUINED_BRICKS);

	// ---------------------------------------------------------------- wood: lumiblossom (pink glowing trees, image 4)
	public static final Block LUMIBLOSSOM_LOG = log("lumiblossom_log", "Lumiblossom Log", MapColor.TERRACOTTA_PINK);
	public static final Block LUMIBLOSSOM_WOOD = register("lumiblossom_wood", "Lumiblossom Wood", RotatedPillarBlock::new,
		woodProps(MapColor.TERRACOTTA_PINK)).model(Model.WOOD).base(() -> ModBlocks.LUMIBLOSSOM_LOG).tool(Tool.AXE)
		.tag("minecraft:logs").tag("minecraft:logs_that_burn").block;
	public static final Block LUMIBLOSSOM_PLANKS = planks("lumiblossom_planks", "Lumiblossom Planks", MapColor.TERRACOTTA_WHITE);
	public static final Block LUMIBLOSSOM_STAIRS = woodStairs("lumiblossom_stairs", "Lumiblossom Stairs", LUMIBLOSSOM_PLANKS);
	public static final Block LUMIBLOSSOM_SLAB = woodSlab("lumiblossom_slab", "Lumiblossom Slab", LUMIBLOSSOM_PLANKS);
	public static final Block LUMIBLOSSOM_FENCE = register("lumiblossom_fence", "Lumiblossom Fence", FenceBlock::new,
		woodProps(MapColor.TERRACOTTA_WHITE)).model(Model.FENCE).base(() -> ModBlocks.LUMIBLOSSOM_PLANKS).tool(Tool.AXE)
		.tag("minecraft:wooden_fences").block;
	public static final Block LUMIBLOSSOM_FENCE_GATE = register("lumiblossom_fence_gate", "Lumiblossom Fence Gate",
		p -> new FenceGateBlock(LUMIBLOSSOM_WOOD_TYPE, p), woodProps(MapColor.TERRACOTTA_WHITE)).model(Model.FENCE_GATE)
		.base(() -> ModBlocks.LUMIBLOSSOM_PLANKS).tool(Tool.AXE).tag("minecraft:fence_gates").block;
	public static final Block LUMIBLOSSOM_SAPLING = sapling("lumiblossom_sapling", "Lumiblossom Sapling", ModTreeGrowers.LUMIBLOSSOM);
	public static final Block LUMIBLOSSOM_LEAVES = register("lumiblossom_leaves", "Lumiblossom Leaves",
		p -> new UntintedParticleLeavesBlock(0.1f, ParticleTypes.CHERRY_LEAVES, p),
		leavesProps(MapColor.COLOR_PINK).lightLevel(s -> 7)).model(Model.LEAVES).sapling(() -> ModBlocks.LUMIBLOSSOM_SAPLING)
		.tool(Tool.HOE).tag("minecraft:leaves").block;
	public static final Block LUMI_LANTERN = register("lumi_lantern", "Lumi Lantern", LumiLanternBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(0.3f).sound(SoundType.SHROOMLIGHT)
			.lightLevel(s -> 15).noOcclusion().pushReaction(PushReaction.DESTROY)).model(Model.CUSTOM).tool(Tool.HOE).block;

	// ---------------------------------------------------------------- wood: glimmerwood (magic forest)
	public static final Block GLIMMERWOOD_LOG = log("glimmerwood_log", "Glimmerwood Log", MapColor.COLOR_CYAN);
	public static final Block GLIMMERWOOD_WOOD = register("glimmerwood_wood", "Glimmerwood Wood", RotatedPillarBlock::new,
		woodProps(MapColor.COLOR_CYAN)).model(Model.WOOD).base(() -> ModBlocks.GLIMMERWOOD_LOG).tool(Tool.AXE)
		.tag("minecraft:logs").tag("minecraft:logs_that_burn").block;
	public static final Block GLIMMERWOOD_PLANKS = planks("glimmerwood_planks", "Glimmerwood Planks", MapColor.COLOR_CYAN);
	public static final Block GLIMMERWOOD_STAIRS = woodStairs("glimmerwood_stairs", "Glimmerwood Stairs", GLIMMERWOOD_PLANKS);
	public static final Block GLIMMERWOOD_SLAB = woodSlab("glimmerwood_slab", "Glimmerwood Slab", GLIMMERWOOD_PLANKS);
	public static final Block GLIMMERWOOD_FENCE = register("glimmerwood_fence", "Glimmerwood Fence", FenceBlock::new,
		woodProps(MapColor.COLOR_CYAN)).model(Model.FENCE).base(() -> ModBlocks.GLIMMERWOOD_PLANKS).tool(Tool.AXE)
		.tag("minecraft:wooden_fences").block;
	public static final Block GLIMMERWOOD_FENCE_GATE = register("glimmerwood_fence_gate", "Glimmerwood Fence Gate",
		p -> new FenceGateBlock(GLIMMERWOOD_WOOD_TYPE, p), woodProps(MapColor.COLOR_CYAN)).model(Model.FENCE_GATE)
		.base(() -> ModBlocks.GLIMMERWOOD_PLANKS).tool(Tool.AXE).tag("minecraft:fence_gates").block;
	public static final Block GLIMMERWOOD_SAPLING = sapling("glimmerwood_sapling", "Glimmerwood Sapling", ModTreeGrowers.GLIMMERWOOD);
	public static final Block GLIMMERWOOD_LEAVES = register("glimmerwood_leaves", "Glimmerwood Leaves",
		p -> new UntintedParticleLeavesBlock(0.02f, ParticleTypes.END_ROD, p),
		leavesProps(MapColor.COLOR_CYAN).lightLevel(s -> 4)).model(Model.LEAVES).sapling(() -> ModBlocks.GLIMMERWOOD_SAPLING)
		.tool(Tool.HOE).tag("minecraft:leaves").block;

	// ---------------------------------------------------------------- plants
	public static final Block GLIMMER_BLOOM = plant("glimmer_bloom", "Glimmer Bloom", MapColor.COLOR_LIGHT_BLUE, 10);
	public static final Block SKY_FERN = plant("sky_fern", "Sky Fern", MapColor.COLOR_CYAN, 0);
	public static final Block DUSKCAP = plant("duskcap", "Duskcap", MapColor.COLOR_PURPLE, 8);
	public static final Block FROSTBELL = plant("frostbell", "Frostbell", MapColor.SNOW, 5);
	public static final Block EMBERBLOOM = plant("emberbloom", "Emberbloom", MapColor.COLOR_ORANGE, 9);

	// ---------------------------------------------------------------- ores (section 5)
	public static final Block MOONSILVER_ORE = ore("moonsilver_ore", "Moonsilver Ore", Tier.STONE, 3.0f);
	public static final Block AQUAMARINE_ORE = ore("aquamarine_ore", "Aquamarine Ore", Tier.IRON, 3.0f);
	public static final Block FROSTITE_ORE = ore("frostite_ore", "Frostite Ore", Tier.IRON, 3.5f);
	public static final Block MAGMITE_ORE = ore("magmite_ore", "Magmite Ore", Tier.IRON, 3.5f);
	public static final Block STORMIUM_ORE = ore("stormium_ore", "Stormium Ore", Tier.IRON, 3.5f);
	public static final Block UMBRITE_ORE = ore("umbrite_ore", "Umbrite Ore", Tier.DIAMOND, 4.5f);
	public static final Block CELESTIUM_ORE = ore("celestium_ore", "Celestium Ore", Tier.DIAMOND, 6.0f);

	public static final Block MOONSILVER_BLOCK = metal("moonsilver_block", "Block of Moonsilver", MapColor.METAL, Tier.STONE);
	public static final Block AQUAMARINE_BLOCK = metal("aquamarine_block", "Block of Aquamarine", MapColor.DIAMOND, Tier.IRON);
	public static final Block FROSTITE_BLOCK = metal("frostite_block", "Block of Frostite", MapColor.ICE, Tier.IRON);
	public static final Block MAGMITE_BLOCK = metal("magmite_block", "Block of Magmite", MapColor.FIRE, Tier.IRON);
	public static final Block STORMIUM_BLOCK = metal("stormium_block", "Block of Stormium", MapColor.COLOR_YELLOW, Tier.IRON);
	public static final Block UMBRITE_BLOCK = metal("umbrite_block", "Block of Umbrite", MapColor.COLOR_PURPLE, Tier.DIAMOND);
	public static final Block DRAGONSTEEL_BLOCK = metal("dragonsteel_block", "Block of Dragonsteel", MapColor.COLOR_RED, Tier.DIAMOND);
	public static final Block CELESTIUM_BLOCK = metal("celestium_block", "Block of Celestium", MapColor.QUARTZ, Tier.DIAMOND);

	// ---------------------------------------------------------------- crystals (ref. image 6)
	public static final Map<CrystalColor, Block> CRYSTAL_BLOCKS = new EnumMap<>(CrystalColor.class);
	public static final Map<CrystalColor, Block> CRYSTAL_CLUSTERS = new EnumMap<>(CrystalColor.class);
	public static final Map<CrystalColor, Block> HANGING_CRYSTALS = new EnumMap<>(CrystalColor.class);

	static {
		for (CrystalColor c : CrystalColor.values()) {
			CRYSTAL_BLOCKS.put(c, register(c.id() + "_crystal_block", c.displayName() + " Crystal Block", GlowCrystalBlock::new,
				BlockBehaviour.Properties.of().mapColor(c.mapColor()).strength(1.5f).sound(SoundType.AMETHYST)
					.lightLevel(s -> 10).requiresCorrectToolForDrops()).model(Model.TRANSLUCENT_CUBE).block);
			CRYSTAL_CLUSTERS.put(c, register(c.id() + "_crystal_cluster", c.displayName() + " Crystal Cluster",
				p -> new AmethystClusterBlock(7.0f, 10.0f, p),
				BlockBehaviour.Properties.of().mapColor(c.mapColor()).forceSolidOn().noOcclusion().sound(SoundType.AMETHYST_CLUSTER)
					.strength(1.5f).lightLevel(s -> 9).pushReaction(PushReaction.DESTROY))
				.model(Model.CLUSTER).drop(BlockInfo.Drop.CUSTOM).block);
			HANGING_CRYSTALS.put(c, register(c.id() + "_hanging_crystal", c.displayName() + " Hanging Crystal",
				HangingCrystalBlock::new,
				BlockBehaviour.Properties.of().mapColor(c.mapColor()).noOcclusion().sound(SoundType.AMETHYST_CLUSTER)
					.strength(1.0f).lightLevel(s -> 12).pushReaction(PushReaction.DESTROY).noCollision())
				.model(Model.HANGING_CRYSTAL).drop(BlockInfo.Drop.CUSTOM).block);
		}
	}

	// ---------------------------------------------------------------- rune blocks (ref. image 5)
	public static final Block SWIRL_RUNE_BLOCK = rune("swirl_rune_block", "Swirl Rune Block", MapColor.COLOR_BLUE, 8);
	public static final Block SUN_RUNE_BLOCK = rune("sun_rune_block", "Sun Rune Block", MapColor.GOLD, 10);
	public static final Block TREE_RUNE_BLOCK = rune("tree_rune_block", "Tree of Life Rune Block", MapColor.QUARTZ, 6);
	public static final Block KNOT_RUNE_BLOCK = rune("knot_rune_block", "Knot Rune Block", MapColor.COLOR_CYAN, 6);
	public static final Block STAR_RUNE_BLOCK = rune("star_rune_block", "Star Rune Block", MapColor.COLOR_PURPLE, 8);
	public static final Block EYE_RUNE_BLOCK = rune("eye_rune_block", "Eye Rune Block", MapColor.COLOR_RED, 7);
	public static final Block VORTEX_BLOCK = rune("vortex_block", "Vortex Block", MapColor.COLOR_LIGHT_BLUE, 12);
	public static final Block ARCANE_PILLAR = register("arcane_pillar", "Arcane Pillar", RotatedPillarBlock::new,
		stoneProps(MapColor.COLOR_BLUE, 2.0f).lightLevel(s -> 6)).model(Model.LOG).block;
	public static final Block ARCANE_LAMP = register("arcane_lamp", "Arcane Lamp", com.family.fantasydimensions.block.ArcaneLampBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(0.8f).sound(SoundType.GLASS)
			.lightLevel(s -> s.getValue(com.family.fantasydimensions.block.ArcaneLampBlock.LIT) ? 15 : 0)).tool(Tool.PICKAXE).model(Model.LAMP).block;
	public static final Block RUNE_GLASS = glass("rune_glass", "Rune Glass", MapColor.COLOR_BLUE);
	public static final Block RUNE_GLASS_PANE = pane("rune_glass_pane", "Rune Glass Pane", RUNE_GLASS);
	public static final Block SHADOW_RUNE_GLASS = glass("shadow_rune_glass", "Shadow Rune Glass", MapColor.COLOR_PURPLE);
	public static final Block SHADOW_RUNE_GLASS_PANE = pane("shadow_rune_glass_pane", "Shadow Rune Glass Pane", SHADOW_RUNE_GLASS);

	// ---------------------------------------------------------------- dragon blocks
	public static final Block DRAGON_NEST = register("dragon_nest", "Dragon Nest", Block::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.6f).sound(SoundType.GRASS))
		.tool(Tool.HOE).block;
	public static final Block DRAGON_BONE_BLOCK = register("dragon_bone_block", "Dragon Bone Block", RotatedPillarBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(2.0f).sound(SoundType.BONE_BLOCK)
			.requiresCorrectToolForDrops().instrument(NoteBlockInstrument.XYLOPHONE)).model(Model.LOG).block;
	public static final Block FIRE_SCALE_BLOCK = scales("fire_scale_block", "Fire Dragon Scale Block", MapColor.COLOR_RED);
	public static final Block ICE_SCALE_BLOCK = scales("ice_scale_block", "Ice Dragon Scale Block", MapColor.ICE);
	public static final Block LIGHTNING_SCALE_BLOCK = scales("lightning_scale_block", "Lightning Dragon Scale Block", MapColor.COLOR_YELLOW);
	public static final Block WATER_SCALE_BLOCK = scales("water_scale_block", "Water Dragon Scale Block", MapColor.COLOR_BLUE);

	// ---------------------------------------------------------------- interactive
	public static final Block SKY_GATEWAY = register("sky_gateway", "Sky Gateway", SkyGatewayBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(5.0f, 1200f).sound(SoundType.AMETHYST)
			.lightLevel(s -> 15).requiresCorrectToolForDrops().noOcclusion()).model(Model.CUSTOM).block;

	// ================================================================= helpers

	public static BlockInfo register(String id, String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, FantasyDimensions.id(id));
		Block block = Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(props.setId(key)));
		return new BlockInfo(block, id, name);
	}

	private static BlockBehaviour.Properties stoneProps(MapColor color, float hardness) {
		return BlockBehaviour.Properties.of().mapColor(color).instrument(NoteBlockInstrument.BASEDRUM)
			.requiresCorrectToolForDrops().strength(hardness, 6.0f);
	}

	private static BlockBehaviour.Properties woodProps(MapColor color) {
		return BlockBehaviour.Properties.of().mapColor(color).instrument(NoteBlockInstrument.BASS).strength(2.0f).sound(SoundType.WOOD).ignitedByLava();
	}

	private static BlockBehaviour.Properties leavesProps(MapColor color) {
		return BlockBehaviour.Properties.of().mapColor(color).strength(0.2f).randomTicks().sound(SoundType.CHERRY_LEAVES)
			.noOcclusion().isValidSpawn((s, l, p, e) -> false).isSuffocating((s, l, p) -> false)
			.isViewBlocking((s, l, p) -> false).ignitedByLava().pushReaction(PushReaction.DESTROY).isRedstoneConductor((s, l, p) -> false);
	}

	private static Block stone(String id, String name, MapColor color, float hardness) {
		return register(id, name, Block::new, stoneProps(color, hardness)).block;
	}

	private static Block stairs(String id, String name, Block base) {
		return register(id, name, p -> new StairBlock(base.defaultBlockState(), p), BlockBehaviour.Properties.ofFullCopy(base))
			.model(Model.STAIRS).base(() -> base).tag("minecraft:stairs").block;
	}

	private static Block slab(String id, String name, Block base) {
		return register(id, name, SlabBlock::new, BlockBehaviour.Properties.ofFullCopy(base))
			.model(Model.SLAB).base(() -> base).drop(BlockInfo.Drop.SLAB).tag("minecraft:slabs").block;
	}

	private static Block wall(String id, String name, Block base) {
		return register(id, name, WallBlock::new, BlockBehaviour.Properties.ofFullCopy(base).forceSolidOn())
			.model(Model.WALL).base(() -> base).tag("minecraft:walls").block;
	}

	private static Block woodStairs(String id, String name, Block base) {
		return register(id, name, p -> new StairBlock(base.defaultBlockState(), p), BlockBehaviour.Properties.ofFullCopy(base))
			.model(Model.STAIRS).base(() -> base).tool(Tool.AXE).tag("minecraft:wooden_stairs").block;
	}

	private static Block woodSlab(String id, String name, Block base) {
		return register(id, name, SlabBlock::new, BlockBehaviour.Properties.ofFullCopy(base))
			.model(Model.SLAB).base(() -> base).drop(BlockInfo.Drop.SLAB).tool(Tool.AXE).tag("minecraft:wooden_slabs").block;
	}

	private static Block log(String id, String name, MapColor color) {
		return register(id, name, RotatedPillarBlock::new, woodProps(color)).model(Model.LOG).tool(Tool.AXE)
			.tag("minecraft:logs").tag("minecraft:logs_that_burn").block;
	}

	private static Block planks(String id, String name, MapColor color) {
		return register(id, name, Block::new, woodProps(color)).tool(Tool.AXE).tag("minecraft:planks").block;
	}

	private static Block sapling(String id, String name, net.minecraft.world.level.block.grower.TreeGrower grower) {
		return register(id, name, p -> new SaplingBlock(grower, p),
			BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().randomTicks().instabreak()
				.sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY))
			.model(Model.CROSS).tool(Tool.NONE).tag("minecraft:saplings").block;
	}

	private static Block plant(String id, String name, MapColor color, int light) {
		return register(id, name, SkyPlantBlock::new,
			BlockBehaviour.Properties.of().mapColor(color).noCollision().instabreak().sound(SoundType.GRASS)
				.lightLevel(s -> light).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY))
			.model(Model.CROSS).tool(Tool.NONE).tag("minecraft:small_flowers").block;
	}

	private static Block ore(String id, String name, Tier tier, float hardness) {
		return register(id, name, p -> new DropExperienceBlock(net.minecraft.util.valueproviders.UniformInt.of(1, 4), p),
			stoneProps(MapColor.STONE, hardness)).tier(tier).drop(BlockInfo.Drop.CUSTOM).block;
	}

	private static Block metal(String id, String name, MapColor color, Tier tier) {
		return register(id, name, Block::new, BlockBehaviour.Properties.of().mapColor(color).requiresCorrectToolForDrops()
			.strength(5.0f, 6.0f).sound(SoundType.METAL)).tier(tier).tag("minecraft:beacon_base_blocks").block;
	}

	private static Block rune(String id, String name, MapColor color, int light) {
		return register(id, name, com.family.fantasydimensions.block.RuneBlock::new,
			stoneProps(color, 2.0f).lightLevel(s -> s.getValue(com.family.fantasydimensions.block.RuneBlock.LIT) ? 15 : light)).block;
	}

	private static Block glass(String id, String name, MapColor color) {
		return register(id, name, TransparentBlock::new,
			BlockBehaviour.Properties.of().mapColor(color).strength(0.3f).sound(SoundType.GLASS).noOcclusion()
				.isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false)
				.isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false))
			.model(Model.TRANSLUCENT_CUBE).drop(BlockInfo.Drop.SILK_ONLY).tool(Tool.NONE).block;
	}

	private static Block pane(String id, String name, Block glass) {
		return register(id, name, IronBarsBlock::new,
			BlockBehaviour.Properties.of().strength(0.3f).sound(SoundType.GLASS).noOcclusion())
			.model(Model.PANE).base(() -> glass).drop(BlockInfo.Drop.SILK_ONLY).tool(Tool.NONE).block;
	}

	private static Block scales(String id, String name, MapColor color) {
		return register(id, name, Block::new, BlockBehaviour.Properties.of().mapColor(color).requiresCorrectToolForDrops()
			.strength(4.0f, 9.0f).sound(SoundType.NETHERITE_BLOCK)).tier(Tier.IRON).block;
	}

	public static void init() {
		FantasyDimensions.LOGGER.info("Registered {} blocks", BuiltInRegistries.BLOCK.keySet().stream()
			.filter(k -> k.getNamespace().equals(FantasyDimensions.MOD_ID)).count());
	}
}
