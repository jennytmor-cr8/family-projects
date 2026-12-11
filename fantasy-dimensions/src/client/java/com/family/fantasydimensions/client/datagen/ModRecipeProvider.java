package com.family.fantasydimensions.client.datagen;

import com.family.fantasydimensions.block.CrystalColor;
import com.family.fantasydimensions.registry.BlockInfo;
import com.family.fantasydimensions.registry.ModBlocks;
import com.family.fantasydimensions.registry.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.item.Item;
import com.family.fantasydimensions.combat.ModCombat;
import com.family.fantasydimensions.combat.ArmorSet;
import com.family.fantasydimensions.combat.StaffFamily;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends FabricRecipeProvider {
	public ModRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public String getName() {
		return "Fantasy Dimensions recipes";
	}

	@Override
	protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
		return new RecipeProvider(registries, output) {
			@Override
			public void buildRecipes() {
				new Recipes(this, registries, output).build();
			}
		};
	}

	/** All recipes. Kept in a helper so the anonymous provider stays readable. */
	static final class Recipes {
		private final RecipeProvider p;
		private final RecipeOutput out;

		Recipes(RecipeProvider p, HolderLookup.Provider registries, RecipeOutput out) {
			this.p = p;
			this.out = out;
		}

		private static String n(ItemLike item) {
			return RecipeProvider.getItemName(item);
		}

		void build() {
			families();
			woods();
			stones();
			metals();
			crystals();
			runes();
			misc();
			dragons();
			combat();
			bosses();
			machines();
		}

		private void families() {
			for (BlockInfo info : BlockInfo.all()) {
				if (info.base == null) {
					continue;
				}
				Block base = info.base.get();
				boolean stone = info.tool == BlockInfo.Tool.PICKAXE;
				switch (info.model) {
					case STAIRS -> {
						p.stairBuilder(info.block, Ingredient.of(base)).unlockedBy(RecipeProvider.getHasName(base), p.has(base)).save(out);
						if (stone) p.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, info.block, base);
					}
					case SLAB -> {
						p.slab(RecipeCategory.BUILDING_BLOCKS, info.block, base);
						if (stone) p.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, info.block, base, 2);
					}
					case WALL -> {
						p.wall(RecipeCategory.DECORATIONS, info.block, base);
						p.stonecutterResultFromBase(RecipeCategory.DECORATIONS, info.block, base);
					}
					case FENCE -> p.fenceBuilder(info.block, Ingredient.of(base)).unlockedBy(RecipeProvider.getHasName(base), p.has(base)).save(out);
					case FENCE_GATE -> p.fenceGateBuilder(info.block, Ingredient.of(base)).unlockedBy(RecipeProvider.getHasName(base), p.has(base)).save(out);
					default -> {}
				}
			}
		}

		private void woods() {
			planks(ModBlocks.LUMIBLOSSOM_PLANKS, ModBlocks.LUMIBLOSSOM_LOG, ModBlocks.LUMIBLOSSOM_WOOD);
			planks(ModBlocks.GLIMMERWOOD_PLANKS, ModBlocks.GLIMMERWOOD_LOG, ModBlocks.GLIMMERWOOD_WOOD);
			p.woodFromLogs(ModBlocks.LUMIBLOSSOM_WOOD, ModBlocks.LUMIBLOSSOM_LOG);
			p.woodFromLogs(ModBlocks.GLIMMERWOOD_WOOD, ModBlocks.GLIMMERWOOD_LOG);
		}

		private void planks(Block planks, Block log, Block wood) {
			p.shapeless(RecipeCategory.BUILDING_BLOCKS, planks, 4).requires(Ingredient.of(log, wood)).group("planks")
				.unlockedBy(RecipeProvider.getHasName(log), p.has(log)).save(out);
		}

		private void stones() {
			p.simpleCookingRecipe("smelting", net.minecraft.world.item.crafting.SmeltingRecipe::new, 200,
				ModBlocks.COBBLED_SKYSTONE, ModBlocks.SKYSTONE, 0.1f);
			p.polished(RecipeCategory.BUILDING_BLOCKS, ModBlocks.POLISHED_SKYSTONE, ModBlocks.SKYSTONE);
			p.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ModBlocks.POLISHED_SKYSTONE, ModBlocks.SKYSTONE);
			p.bricksBuilder(RecipeCategory.BUILDING_BLOCKS, ModBlocks.SKYSTONE_BRICKS, Ingredient.of(ModBlocks.POLISHED_SKYSTONE))
				.unlockedBy(RecipeProvider.getHasName(ModBlocks.POLISHED_SKYSTONE), p.has(ModBlocks.POLISHED_SKYSTONE)).save(out);
			p.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, ModBlocks.SKYSTONE_BRICKS, ModBlocks.SKYSTONE);

			p.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.SUNSTONE, 4).pattern("SC").pattern("CS")
				.define('S', Items.SANDSTONE).define('C', ModBlocks.COBBLED_SKYSTONE)
				.unlockedBy(RecipeProvider.getHasName(ModBlocks.COBBLED_SKYSTONE), p.has(ModBlocks.COBBLED_SKYSTONE)).save(out);
			p.bricksBuilder(RecipeCategory.BUILDING_BLOCKS, ModBlocks.SUNSTONE_BRICKS, Ingredient.of(ModBlocks.SUNSTONE))
				.unlockedBy(RecipeProvider.getHasName(ModBlocks.SUNSTONE), p.has(ModBlocks.SUNSTONE)).save(out);
			p.pillarBuilder(RecipeCategory.BUILDING_BLOCKS, ModBlocks.SUNSTONE_PILLAR, Ingredient.of(ModBlocks.SUNSTONE))
				.unlockedBy(RecipeProvider.getHasName(ModBlocks.SUNSTONE), p.has(ModBlocks.SUNSTONE)).save(out);
			p.chiseled(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CHISELED_SUNSTONE, ModBlocks.SUNSTONE_BRICK_SLAB);
			for (Block b : List.of(ModBlocks.SUNSTONE_BRICKS, ModBlocks.SUNSTONE_PILLAR, ModBlocks.CHISELED_SUNSTONE)) {
				p.stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, b, ModBlocks.SUNSTONE);
			}

			p.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.VERDANT_TILES, 8).pattern("BBB").pattern("BDB").pattern("BBB")
				.define('B', ModBlocks.SKYSTONE_BRICKS).define('D', Items.DYE.green())
				.unlockedBy(RecipeProvider.getHasName(ModBlocks.SKYSTONE_BRICKS), p.has(ModBlocks.SKYSTONE_BRICKS)).save(out);

			p.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RUINED_BRICKS, 4).pattern("CG").pattern("GC")
				.define('C', ModBlocks.COBBLED_SKYSTONE).define('G', Items.GRAVEL)
				.unlockedBy(RecipeProvider.getHasName(ModBlocks.COBBLED_SKYSTONE), p.has(ModBlocks.COBBLED_SKYSTONE)).save(out);
			p.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.MOSSY_RUINED_BRICKS).requires(ModBlocks.RUINED_BRICKS).requires(Items.VINE)
				.unlockedBy(RecipeProvider.getHasName(ModBlocks.RUINED_BRICKS), p.has(ModBlocks.RUINED_BRICKS)).save(out);
			p.simpleCookingRecipe("smelting", net.minecraft.world.item.crafting.SmeltingRecipe::new, 200,
				ModBlocks.RUINED_BRICKS, ModBlocks.CRACKED_RUINED_BRICKS, 0.1f);
		}

		private void ore(ItemLike result, float xp, ItemLike... inputs) {
			List<ItemLike> list = List.of(inputs);
			p.oreSmelting(list, RecipeCategory.MISC, CookingBookCategory.MISC, result, xp, 200, n(result));
			p.oreBlasting(list, RecipeCategory.MISC, CookingBookCategory.MISC, result, xp, 100, n(result));
		}

		private void metals() {
			ore(ModItems.MOONSILVER_INGOT, 0.7f, ModItems.RAW_MOONSILVER, ModBlocks.MOONSILVER_ORE);
			ore(ModItems.POLISHED_AQUAMARINE, 0.8f, ModItems.AQUAMARINE_SHARD, ModBlocks.AQUAMARINE_ORE);
			ore(ModItems.MAGMITE_INGOT, 1.0f, ModItems.MAGMITE_CHUNK, ModBlocks.MAGMITE_ORE);
			ore(ModItems.CHARGED_STORMIUM, 1.0f, ModItems.RAW_STORMIUM, ModBlocks.STORMIUM_ORE);
			ore(ModItems.FROST_SHARD, 0.5f, ModBlocks.FROSTITE_ORE);
			ore(ModItems.UMBRITE_SHARD, 0.5f, ModBlocks.UMBRITE_ORE);
			ore(ModItems.CELESTIUM_FRAGMENT, 1.0f, ModBlocks.CELESTIUM_ORE);

			alloy(ModItems.FROSTITE_INGOT, ModItems.FROST_SHARD, ModItems.MOONSILVER_INGOT);
			alloy(ModItems.UMBRITE_INGOT, ModItems.UMBRITE_SHARD, ModItems.MOONSILVER_INGOT);
			alloy(ModItems.CELESTIUM_INGOT, ModItems.CELESTIUM_FRAGMENT, Items.GOLD_INGOT);

			p.nineBlockStorageRecipesWithCustomPacking(RecipeCategory.MISC, ModItems.MOONSILVER_NUGGET,
				RecipeCategory.MISC, ModItems.MOONSILVER_INGOT, "moonsilver_ingot_from_nuggets", "moonsilver_ingot");
			storage(ModItems.MOONSILVER_INGOT, ModBlocks.MOONSILVER_BLOCK);
			storage(ModItems.POLISHED_AQUAMARINE, ModBlocks.AQUAMARINE_BLOCK);
			storage(ModItems.FROSTITE_INGOT, ModBlocks.FROSTITE_BLOCK);
			storage(ModItems.MAGMITE_INGOT, ModBlocks.MAGMITE_BLOCK);
			storage(ModItems.CHARGED_STORMIUM, ModBlocks.STORMIUM_BLOCK);
			storage(ModItems.UMBRITE_INGOT, ModBlocks.UMBRITE_BLOCK);
			storage(ModItems.DRAGONSTEEL_INGOT, ModBlocks.DRAGONSTEEL_BLOCK);
			storage(ModItems.CELESTIUM_INGOT, ModBlocks.CELESTIUM_BLOCK);
		}

		private void alloy(Item result, Item shard, Item binder) {
			p.shapeless(RecipeCategory.MISC, result).requires(shard, 4).requires(binder)
				.unlockedBy(RecipeProvider.getHasName(shard), p.has(shard)).save(out, "fantasydimensions:" + n(result) + "_from_" + n(shard));
		}

		private void storage(ItemLike unpacked, ItemLike packed) {
			p.nineBlockStorageRecipes(RecipeCategory.MISC, unpacked, RecipeCategory.BUILDING_BLOCKS, packed);
		}

		private void crystals() {
			for (CrystalColor c : CrystalColor.values()) {
				Item shard = ModItems.CRYSTAL_SHARDS.get(c);
				Block block = ModBlocks.CRYSTAL_BLOCKS.get(c);
				p.twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, block, shard);
				p.shaped(RecipeCategory.DECORATIONS, ModBlocks.CRYSTAL_CLUSTERS.get(c), 2).pattern("S S").pattern(" B ")
					.define('S', shard).define('B', block)
					.unlockedBy(RecipeProvider.getHasName(shard), p.has(shard)).save(out);
				p.shaped(RecipeCategory.DECORATIONS, ModBlocks.HANGING_CRYSTALS.get(c), 3).pattern("B").pattern("S").pattern("S")
					.define('S', shard).define('B', block)
					.unlockedBy(RecipeProvider.getHasName(shard), p.has(shard)).save(out);
			}
		}

		private void rune(Block result, CrystalColor color) {
			Item shard = ModItems.CRYSTAL_SHARDS.get(color);
			p.shaped(RecipeCategory.BUILDING_BLOCKS, result, 4).pattern("PSP").pattern("SIS").pattern("PSP")
				.define('P', ModBlocks.POLISHED_SKYSTONE).define('S', shard).define('I', ModItems.MOONSILVER_INGOT)
				.unlockedBy(RecipeProvider.getHasName(shard), p.has(shard)).save(out);
		}

		private void runes() {
			rune(ModBlocks.SWIRL_RUNE_BLOCK, CrystalColor.BLUE);
			rune(ModBlocks.SUN_RUNE_BLOCK, CrystalColor.YELLOW);
			rune(ModBlocks.TREE_RUNE_BLOCK, CrystalColor.LIME);
			rune(ModBlocks.KNOT_RUNE_BLOCK, CrystalColor.CYAN);
			rune(ModBlocks.STAR_RUNE_BLOCK, CrystalColor.PURPLE);
			rune(ModBlocks.EYE_RUNE_BLOCK, CrystalColor.RED);
			p.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.VORTEX_BLOCK, 4).pattern(" R ").pattern("RER").pattern(" R ")
				.define('R', ModBlocks.SWIRL_RUNE_BLOCK).define('E', Items.ENDER_PEARL)
				.unlockedBy(RecipeProvider.getHasName(ModBlocks.SWIRL_RUNE_BLOCK), p.has(ModBlocks.SWIRL_RUNE_BLOCK)).save(out);
			Item blue = ModItems.CRYSTAL_SHARDS.get(CrystalColor.BLUE);
			Item cyan = ModItems.CRYSTAL_SHARDS.get(CrystalColor.CYAN);
			Item purple = ModItems.CRYSTAL_SHARDS.get(CrystalColor.PURPLE);
			p.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.ARCANE_PILLAR, 2).pattern("P").pattern("S").pattern("P")
				.define('P', ModBlocks.POLISHED_SKYSTONE).define('S', blue)
				.unlockedBy(RecipeProvider.getHasName(blue), p.has(blue)).save(out);
			p.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.ARCANE_LAMP).pattern("GSG").pattern("SLS").pattern("GSG")
				.define('G', Items.GLASS).define('S', cyan).define('L', Items.GLOWSTONE)
				.unlockedBy(RecipeProvider.getHasName(cyan), p.has(cyan)).save(out);
			p.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RUNE_GLASS, 8).pattern("GGG").pattern("GSG").pattern("GGG")
				.define('G', Items.GLASS).define('S', blue)
				.unlockedBy(RecipeProvider.getHasName(blue), p.has(blue)).save(out);
			p.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.SHADOW_RUNE_GLASS, 8).pattern("GGG").pattern("GSG").pattern("GGG")
				.define('G', Items.GLASS).define('S', purple)
				.unlockedBy(RecipeProvider.getHasName(purple), p.has(purple)).save(out);
			p.stainedGlassPaneFromStainedGlass(ModBlocks.RUNE_GLASS_PANE, ModBlocks.RUNE_GLASS);
			p.stainedGlassPaneFromStainedGlass(ModBlocks.SHADOW_RUNE_GLASS_PANE, ModBlocks.SHADOW_RUNE_GLASS);
		}

		private void dragons() {
			Item pink = ModItems.CRYSTAL_SHARDS.get(CrystalColor.PINK);
			p.shapeless(RecipeCategory.FOOD, com.family.fantasydimensions.dragon.ModDragons.DRAGON_TREAT, 2)
				.requires(Items.COOKED_BEEF).requires(Items.SWEET_BERRIES).requires(pink)
				.unlockedBy(RecipeProvider.getHasName(pink), p.has(pink)).save(out);
			p.shaped(RecipeCategory.TOOLS, com.family.fantasydimensions.dragon.ModDragons.DRAGON_WHISTLE).pattern("  M").pattern(" B ").pattern("S  ")
				.define('M', ModItems.MOONSILVER_INGOT).define('B', Items.BONE).define('S', Items.STRING)
				.unlockedBy(RecipeProvider.getHasName(ModItems.MOONSILVER_INGOT), p.has(ModItems.MOONSILVER_INGOT)).save(out);
			p.shaped(RecipeCategory.DECORATIONS, com.family.fantasydimensions.dragon.ModDragons.DRAGON_INCUBATOR).pattern("CNC").pattern("MGM").pattern("PPP")
				.define('C', Items.COPPER_INGOT).define('N', ModBlocks.DRAGON_NEST).define('M', ModItems.MAGMITE_INGOT)
				.define('G', Items.MAGMA_BLOCK).define('P', ModBlocks.POLISHED_SKYSTONE)
				.unlockedBy(RecipeProvider.getHasName(ModItems.MAGMITE_INGOT), p.has(ModItems.MAGMITE_INGOT)).save(out);
			armor(com.family.fantasydimensions.dragon.ModDragons.MOONSILVER_DRAGON_ARMOR, ModItems.MOONSILVER_INGOT);
			armor(com.family.fantasydimensions.dragon.ModDragons.DRAGONSTEEL_DRAGON_ARMOR, ModItems.DRAGONSTEEL_INGOT);
			armor(com.family.fantasydimensions.dragon.ModDragons.CELESTIUM_DRAGON_ARMOR, ModItems.CELESTIUM_INGOT);
		}

		// ---------------------------------------------------------------- weapons, staffs, armor
		private void bosses() {
			Item scale = ModCombat.DRAGON_SCALE;
			p.shaped(RecipeCategory.DECORATIONS, com.family.fantasydimensions.boss.ModBosses.ANCIENT_ALTAR).pattern("CRC").pattern("PEP").pattern("PPP")
				.define('C', ModItems.CELESTIUM_FRAGMENT).define('R', ModBlocks.STAR_RUNE_BLOCK).define('E', Items.ENDER_EYE)
				.define('P', ModBlocks.POLISHED_SKYSTONE)
				.unlockedBy(RecipeProvider.getHasName(ModItems.CELESTIUM_FRAGMENT), p.has(ModItems.CELESTIUM_FRAGMENT)).save(out);
			Item purple = ModItems.CRYSTAL_SHARDS.get(CrystalColor.PURPLE);
			Object[][] sigils = {
				{"inferno_sigil", scale, ModItems.MAGMITE_INGOT},
				{"glacier_sigil", scale, ModItems.FROSTITE_INGOT},
				{"tempest_sigil", scale, ModItems.CHARGED_STORMIUM},
				{"abyss_sigil", scale, ModItems.POLISHED_AQUAMARINE},
				{"crystal_sigil", purple, ModItems.CELESTIUM_FRAGMENT},
				{"shadow_sigil", ModItems.UMBRITE_SHARD, Items.ENDER_EYE},
			};
			for (Object[] sg : sigils) {
				Item result = com.family.fantasydimensions.boss.ModBosses.SIGILS.get((String) sg[0]);
				Item ring = (Item) sg[1];
				Item core = (Item) sg[2];
				p.shaped(RecipeCategory.MISC, result).pattern("GXG").pattern("XCX").pattern("GXG")
					.define('G', Items.GOLD_INGOT).define('X', ring).define('C', core)
					.unlockedBy(RecipeProvider.getHasName(core), p.has(core)).save(out);
			}
		}

		private void machines() {
			Item purple = ModItems.CRYSTAL_SHARDS.get(CrystalColor.PURPLE);
			p.shaped(RecipeCategory.DECORATIONS, com.family.fantasydimensions.machine.ModMachines.ARCANE_INFUSER).pattern(" S ").pattern("RTR").pattern("PPP")
				.define('S', purple).define('R', ModBlocks.STAR_RUNE_BLOCK).define('T', Items.ENCHANTING_TABLE)
				.define('P', ModBlocks.POLISHED_SKYSTONE)
				.unlockedBy(RecipeProvider.getHasName(purple), p.has(purple)).save(out);
			p.shaped(RecipeCategory.DECORATIONS, com.family.fantasydimensions.machine.ModMachines.RUNIC_COFFER).pattern("PRP").pattern("CSC").pattern("PPP")
				.define('P', ModBlocks.POLISHED_SKYSTONE).define('R', ModBlocks.STAR_RUNE_BLOCK).define('C', Items.CHEST).define('S', purple)
				.unlockedBy(RecipeProvider.getHasName(Items.CHEST), p.has(Items.CHEST)).save(out);
			p.shapeless(RecipeCategory.MISC, com.family.fantasydimensions.bestiary.Bestiary.BOOK).requires(Items.BOOK).requires(purple)
				.requires(Items.FEATHER).unlockedBy(RecipeProvider.getHasName(Items.BOOK), p.has(Items.BOOK)).save(out);
		}

		private void combat() {
			Item scale = ModCombat.DRAGON_SCALE;
			alloy(ModItems.DRAGONSTEEL_INGOT, scale, ModItems.MAGMITE_INGOT);

			tool(ModCombat.MOONSILVER_SWORD, ModItems.MOONSILVER_INGOT, " X ", " X ", " S ");
			tool(ModCombat.MOONSILVER_AXE, ModItems.MOONSILVER_INGOT, "XX ", "XS ", " S ");
			tool(ModCombat.MOONSILVER_PICKAXE, ModItems.MOONSILVER_INGOT, "XXX", " S ", " S ");
			tool(ModCombat.MOONSILVER_SPEAR, ModItems.MOONSILVER_INGOT, "  X", " S ", "S  ");
			tool(ModCombat.DRAGONSTEEL_SWORD, ModItems.DRAGONSTEEL_INGOT, " X ", " X ", " S ");
			tool(ModCombat.DRAGONSTEEL_PICKAXE, ModItems.DRAGONSTEEL_INGOT, "XXX", " S ", " S ");

			weapon(ModCombat.FROSTBITE_BLADE, ModItems.FROSTITE_INGOT, shard(CrystalColor.CYAN), " X ", "YXY", " S ");
			weapon(ModCombat.MAGMA_CLEAVER, ModItems.MAGMITE_INGOT, shard(CrystalColor.ORANGE), " XX", "YX ", "S  ");
			weapon(ModCombat.GALEWIND_KATANA, ModItems.MOONSILVER_INGOT, shard(CrystalColor.LIME), "  X", " XY", "S  ");
			weapon(ModCombat.TIDECUTTER_GREATSWORD, ModItems.POLISHED_AQUAMARINE, Items.GOLD_INGOT, " X ", "XXX", "YSY");
			weapon(ModCombat.SKYSHATTER, ModItems.CELESTIUM_INGOT, shard(CrystalColor.RED), " X ", "XXX", "YSY");
			weapon(ModCombat.STORMRUNE_GREATSWORD, ModItems.CHARGED_STORMIUM, shard(CrystalColor.CYAN), " X ", "XXX", "YSY");
			weapon(ModCombat.NIGHTSPIRE_HALBERD, ModItems.UMBRITE_INGOT, shard(CrystalColor.RED), " XY", " SX", "S  ");
			weapon(ModCombat.MOONSILVER_BATTLEAXE, ModItems.MOONSILVER_INGOT, shard(CrystalColor.LIME), "XYX", "XSX", " S ");
			weapon(ModCombat.STARFALL_HAMMER, ModItems.DRAGONSTEEL_INGOT, ModItems.CELESTIUM_INGOT, "XYX", "XSX", " S ");
			p.shaped(RecipeCategory.COMBAT, ModCombat.BONECALLER_SCEPTER).pattern(" B ").pattern("UGU").pattern(" G ")
				.define('B', Items.BONE_BLOCK).define('U', ModItems.UMBRITE_INGOT).define('G', Items.GOLD_INGOT)
				.unlockedBy(RecipeProvider.getHasName(ModItems.UMBRITE_INGOT), p.has(ModItems.UMBRITE_INGOT)).save(out);

			p.shaped(RecipeCategory.COMBAT, ModCombat.GLIMMERWOOD_LONGBOW).pattern(" PS").pattern("PCS").pattern(" PS")
				.define('P', ModBlocks.GLIMMERWOOD_PLANKS).define('S', Items.STRING).define('C', shard(CrystalColor.CYAN))
				.unlockedBy(RecipeProvider.getHasName(ModBlocks.GLIMMERWOOD_PLANKS), p.has(ModBlocks.GLIMMERWOOD_PLANKS)).save(out);
			p.shaped(RecipeCategory.COMBAT, ModCombat.DRAGONBONE_BOW).pattern(" BS").pattern("BDS").pattern(" BS")
				.define('B', Items.BONE).define('S', Items.STRING).define('D', scale)
				.unlockedBy(RecipeProvider.getHasName(scale), p.has(scale)).save(out);

			for (var e : ModCombat.STAFF_ITEMS.entrySet()) {
				ModCombat.StaffDef d = e.getKey();
				ItemLike core = switch (d.family()) {
					case GEMWOOD -> Items.STICK;
					case LANTERN -> Items.LANTERN;
					case PHIAL -> Items.GLASS_BOTTLE;
					case TIDEHOOK -> ModItems.POLISHED_AQUAMARINE;
					case SNOWFLAKE -> ModItems.FROST_SHARD;
					case ORBIT -> ModItems.UMBRITE_SHARD;
					case WINGSTONE -> switch (d.variant()) {
						case "bronze" -> Items.COPPER_INGOT;
						case "silver" -> ModItems.MOONSILVER_INGOT;
						default -> Items.GOLD_INGOT;
					};
					case RUNEFRAME -> ModItems.CELESTIUM_INGOT;
				};
				ItemLike gem = switch (d.variant()) {
					case "green", "lime" -> shard(CrystalColor.LIME);
					case "blue" -> shard(CrystalColor.BLUE);
					case "purple", "violet" -> shard(CrystalColor.PURPLE);
					case "pink" -> shard(CrystalColor.PINK);
					case "red" -> shard(CrystalColor.RED);
					case "cyan" -> shard(CrystalColor.CYAN);
					case "yellow" -> shard(CrystalColor.YELLOW);
					case "white" -> Items.QUARTZ;
					case "bronze" -> shard(CrystalColor.CYAN);
					case "silver" -> shard(CrystalColor.PURPLE);
					case "gold" -> shard(CrystalColor.PINK);
					default -> throw new IllegalStateException(d.variant());
				};
				var r = p.shaped(RecipeCategory.COMBAT, e.getValue());
				if (d.family() == StaffFamily.GEMWOOD) {
					r.pattern("  G").pattern(" S ").pattern("S  ");
				} else {
					r.pattern("  C").pattern(" G ").pattern("S  ").define('C', core);
				}
				r.define('G', gem).define('S', Items.STICK)
					.unlockedBy(RecipeProvider.getHasName(gem), p.has(gem)).save(out);
			}

			for (ArmorSet set : ArmorSet.values()) {
				Item m = switch (set) {
					case MOONSILVER -> ModItems.MOONSILVER_INGOT;
					case INFERNAL -> ModItems.MAGMITE_INGOT;
					case FROST -> ModItems.FROSTITE_INGOT;
					case VOID -> ModItems.UMBRITE_INGOT;
					case DRAGONSCALE -> scale;
				};
				armorPiece(set.pieces.get(ArmorType.HELMET), m, "XXX", "X X");
				armorPiece(set.pieces.get(ArmorType.CHESTPLATE), m, "X X", "XXX", "XXX");
				armorPiece(set.pieces.get(ArmorType.LEGGINGS), m, "XXX", "X X", "X X");
				armorPiece(set.pieces.get(ArmorType.BOOTS), m, "X X", "X X");
			}
		}

		private Item shard(CrystalColor c) {
			return ModItems.CRYSTAL_SHARDS.get(c);
		}

		private void tool(Item result, Item metal, String... rows) {
			var r = p.shaped(RecipeCategory.COMBAT, result);
			for (String row : rows) {
				r.pattern(row);
			}
			r.define('X', metal).define('S', Items.STICK).unlockedBy(RecipeProvider.getHasName(metal), p.has(metal)).save(out);
		}

		private void weapon(Item result, ItemLike metal, ItemLike accent, String... rows) {
			var r = p.shaped(RecipeCategory.COMBAT, result);
			for (String row : rows) {
				r.pattern(row);
			}
			r.define('X', metal).define('Y', accent).define('S', Items.STICK)
				.unlockedBy(RecipeProvider.getHasName(metal), p.has(metal)).save(out);
		}

		private void armorPiece(Item result, Item material, String... rows) {
			var r = p.shaped(RecipeCategory.COMBAT, result);
			for (String row : rows) {
				r.pattern(row);
			}
			r.define('X', material).unlockedBy(RecipeProvider.getHasName(material), p.has(material)).save(out);
		}

		private void armor(Item result, Item metal) {
			p.shaped(RecipeCategory.COMBAT, result).pattern("X X").pattern("XLX").pattern("XXX")
				.define('X', metal).define('L', Items.LEATHER)
				.unlockedBy(RecipeProvider.getHasName(metal), p.has(metal)).save(out);
		}

		private void misc() {
			p.shaped(RecipeCategory.TRANSPORTATION, ModBlocks.SKY_GATEWAY).pattern("OAO").pattern("AEA").pattern("ODO")
				.define('O', Items.OBSIDIAN).define('A', Items.AMETHYST_SHARD).define('E', Items.ENDER_PEARL).define('D', Items.DIAMOND)
				.unlockedBy(RecipeProvider.getHasName(Items.ENDER_PEARL), p.has(Items.ENDER_PEARL)).save(out);
			Item pink = ModItems.CRYSTAL_SHARDS.get(CrystalColor.PINK);
			p.shaped(RecipeCategory.DECORATIONS, ModBlocks.LUMI_LANTERN, 2).pattern(" L ").pattern("PGP")
				.define('L', ModBlocks.LUMIBLOSSOM_LEAVES).define('P', pink).define('G', Items.GLOWSTONE_DUST)
				.unlockedBy(RecipeProvider.getHasName(ModBlocks.LUMIBLOSSOM_LEAVES), p.has(ModBlocks.LUMIBLOSSOM_LEAVES)).save(out);
			p.shaped(RecipeCategory.DECORATIONS, ModBlocks.DRAGON_NEST, 4).pattern("SHS").pattern("HHH")
				.define('S', Items.STICK).define('H', Items.HAY_BLOCK)
				.unlockedBy(RecipeProvider.getHasName(Items.HAY_BLOCK), p.has(Items.HAY_BLOCK)).save(out);
		}
	}
}
