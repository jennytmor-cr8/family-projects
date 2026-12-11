package com.family.fantasydimensions.machine;

import com.family.fantasydimensions.FantasyDimensions;
import com.family.fantasydimensions.registry.BlockInfo;
import com.family.fantasydimensions.registry.ModBlocks;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.Set;

/** Magical machines and storage: the Arcane Infuser and the Runic Coffer. */
public final class ModMachines {
	private ModMachines() {
	}

	public static final Block ARCANE_INFUSER = ModBlocks.register("arcane_infuser", "Arcane Infuser", ArcaneInfuserBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(4F, 12F).sound(SoundType.DEEPSLATE_TILES)
			.lightLevel(s -> s.getValue(ArcaneInfuserBlock.LIT) ? 13 : 6).requiresCorrectToolForDrops().noOcclusion())
		.model(BlockInfo.Model.ORIENTABLE).tier(BlockInfo.Tier.IRON).block;

	public static final Block RUNIC_COFFER = ModBlocks.register("runic_coffer", "Runic Coffer", RunicCofferBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(3F, 8F).sound(SoundType.WOOD).lightLevel(s -> 4))
		.model(BlockInfo.Model.ORIENTABLE).tool(BlockInfo.Tool.AXE).block;

	public static final BlockEntityType<ArcaneInfuserBlockEntity> ARCANE_INFUSER_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
		FantasyDimensions.id("arcane_infuser"), new BlockEntityType<>(ArcaneInfuserBlockEntity::new, Set.of(ARCANE_INFUSER)));
	public static final BlockEntityType<RunicCofferBlockEntity> RUNIC_COFFER_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
		FantasyDimensions.id("runic_coffer"), new BlockEntityType<>(RunicCofferBlockEntity::new, Set.of(RUNIC_COFFER)));

	public static final MenuType<InfuserMenu> INFUSER_MENU = Registry.register(BuiltInRegistries.MENU, FantasyDimensions.id("arcane_infuser"),
		new MenuType<>(InfuserMenu::new, FeatureFlags.VANILLA_SET));

	public static void init() {
		// class load registers everything
	}
}
