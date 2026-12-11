package com.family.fantasydimensions.client.datagen;

import com.family.fantasydimensions.block.HangingCrystalBlock;
import com.family.fantasydimensions.registry.BlockInfo;
import com.family.fantasydimensions.registry.ModItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import com.family.fantasydimensions.combat.ModCombat;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static net.minecraft.client.data.models.BlockModelGenerators.plainVariant;

public class ModModelProvider extends FabricModelProvider {
	public ModModelProvider(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators gen) {
		Set<Block> done = new HashSet<>();

		// Block families (stairs / slabs / walls / fences share their base block's texture).
		Map<Block, List<BlockInfo>> families = new LinkedHashMap<>();
		for (BlockInfo info : BlockInfo.all()) {
			switch (info.model) {
				case STAIRS, SLAB, WALL, FENCE, FENCE_GATE ->
					families.computeIfAbsent(info.base.get(), b -> new ArrayList<>()).add(info);
				default -> {}
			}
		}
		families.forEach((base, members) -> {
			BlockModelGenerators.BlockFamilyProvider fam = gen.family(base);
			done.add(base);
			for (BlockInfo m : members) {
				switch (m.model) {
					case STAIRS -> fam.stairs(m.block);
					case SLAB -> fam.slab(m.block);
					case WALL -> fam.wall(m.block);
					case FENCE -> fam.fence(m.block);
					case FENCE_GATE -> fam.fenceGate(m.block);
					default -> {}
				}
				done.add(m.block);
			}
		});

		// Logs that have a matching "wood" block.
		for (BlockInfo info : BlockInfo.all()) {
			if (info.model == BlockInfo.Model.WOOD) {
				Block log = info.base.get();
				gen.woodProvider(log).logWithHorizontal(log).wood(info.block);
				done.add(log);
				done.add(info.block);
			}
		}

		// Glass + panes.
		for (BlockInfo info : BlockInfo.all()) {
			if (info.model == BlockInfo.Model.PANE) {
				gen.createGlassBlocks(info.base.get(), info.block);
				done.add(info.base.get());
				done.add(info.block);
			}
		}

		for (BlockInfo info : BlockInfo.all()) {
			Block block = info.block;
			if (done.contains(block)) {
				continue;
			}
			switch (info.model) {
				case CUBE -> gen.createTrivialCube(block);
				case TRANSLUCENT_CUBE -> gen.createTrivialBlock(block, TexturedModel.CUBE.updateTexture(TextureMapping::forceAllTranslucent));
				case LOG, COLUMN -> gen.woodProvider(block).logWithHorizontal(block);
				case CROSS -> gen.createCrossBlockWithDefaultItem(block, BlockModelGenerators.PlantType.NOT_TINTED);
				case LEAVES -> gen.createTrivialBlock(block, TexturedModel.LEAVES);
				case CLUSTER -> {
					gen.createAmethystCluster(block);
					gen.registerSimpleFlatItemModel(block);
				}
				case HANGING_CRYSTAL -> hangingCrystal(gen, block);
				case EGG -> {
					Identifier base = ModelLocationUtils.getModelLocation(block);
					gen.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
						.with(PropertyDispatch.initial(com.family.fantasydimensions.dragon.DragonEggBlock.CRACKS)
							.select(0, plainVariant(base))
							.select(1, plainVariant(base.withSuffix("_cracked1")))
							.select(2, plainVariant(base.withSuffix("_cracked2")))));
				}
				case GRASS -> grass(gen, block);
				case CUSTOM, LANTERN -> gen.blockStateOutput.accept(
					MultiVariantGenerator.dispatch(block, plainVariant(ModelLocationUtils.getModelLocation(block))));
				case ORIENTABLE -> gen.blockStateOutput.accept(
					MultiVariantGenerator.dispatch(block, plainVariant(ModelLocationUtils.getModelLocation(block)))
						.with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
				case LAMP -> {
					MultiVariant on = plainVariant(ModelTemplates.CUBE_ALL.create(block, TextureMapping.cube(block), gen.modelOutput));
					MultiVariant off = plainVariant(ModelTemplates.CUBE_ALL.createWithSuffix(block, "_off",
						TextureMapping.cube(TextureMapping.getBlockTexture(block, "_off")), gen.modelOutput));
					gen.blockStateOutput.accept(MultiVariantGenerator.dispatch(block).with(
						PropertyDispatch.initial(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT).select(true, on).select(false, off)));
				}
				default -> throw new IllegalStateException("No model generator for " + info.id + " (" + info.model + ")");
			}
		}
	}

	private static void hangingCrystal(BlockModelGenerators gen, Block block) {
		Material tipTex = TextureMapping.getBlockTexture(block, "_tip");
		Material bodyTex = TextureMapping.getBlockTexture(block, "_body");
		MultiVariant tip = plainVariant(ModelTemplates.CROSS.createWithSuffix(block, "_tip", TextureMapping.cross(tipTex), gen.modelOutput));
		MultiVariant body = plainVariant(ModelTemplates.CROSS.createWithSuffix(block, "_body", TextureMapping.cross(bodyTex), gen.modelOutput));
		gen.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
			.with(PropertyDispatch.initial(HangingCrystalBlock.TIP).select(true, tip).select(false, body)));
		gen.registerSimpleFlatItemModel(block, "_tip");
	}

	private static void grass(BlockModelGenerators gen, Block block) {
		String dirt = block.builtInRegistryHolder().key().identifier().getPath().equals("dusk_grass_block") ? "shadow_soil" : "sky_dirt";
		TextureMapping mapping = new TextureMapping()
			.put(TextureSlot.TOP, TextureMapping.getBlockTexture(block, "_top"))
			.put(TextureSlot.SIDE, TextureMapping.getBlockTexture(block, "_side"))
			.put(TextureSlot.BOTTOM, new Material(Identifier.fromNamespaceAndPath("fantasydimensions", "block/" + dirt)));
		Identifier model = ModelTemplates.CUBE_BOTTOM_TOP.create(block, mapping, gen.modelOutput);
		gen.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.createRotatedVariants(
			BlockModelGenerators.plainModel(model))));
	}

	@Override
	public void generateItemModels(ItemModelGenerators gen) {
		for (Item item : ModItems.FLAT) {
			gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
		}
		for (Item item : ModItems.HANDHELD) {
			gen.generateFlatItem(item, ModelTemplates.FLAT_HANDHELD_ITEM);
		}
		for (Item item : ModCombat.HANDHELD) {
			gen.generateFlatItem(item, ModelTemplates.FLAT_HANDHELD_ITEM);
		}
		for (Item item : ModCombat.LARGE) {
			gen.generateFlatItem(item, LARGE_HANDHELD);
		}
		for (Item item : ModCombat.STAFFS) {
			gen.generateFlatItem(item, STAFF);
		}
		for (Item item : ModCombat.BOWS) {
			gen.generateBow(item);
		}
		for (Item item : ModCombat.SPEARS) {
			gen.generateSpear(item);
		}
		for (Item item : ModCombat.ARMOR) {
			gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
		}
		for (Item item : com.family.fantasydimensions.creature.ModCreatures.SPAWN_EGGS.values()) {
			gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
		}
	}

	private static final ModelTemplate LARGE_HANDHELD = new ModelTemplate(
		java.util.Optional.of(Identifier.fromNamespaceAndPath("fantasydimensions", "item/large_handheld")), java.util.Optional.empty(), TextureSlot.LAYER0);
	private static final ModelTemplate STAFF = new ModelTemplate(
		java.util.Optional.of(Identifier.fromNamespaceAndPath("fantasydimensions", "item/staff")), java.util.Optional.empty(), TextureSlot.LAYER0);
}
