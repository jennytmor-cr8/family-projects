package com.family.fantasydimensions.client.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class FantasyDimensionsDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator generator) {
		FabricDataGenerator.Pack pack = generator.createPack();
		pack.addProvider(ModModelProvider::new);
		pack.addProvider(ModBlockLootProvider::new);
		ModTagProviders.Blocks blockTags = pack.addProvider(ModTagProviders.Blocks::new);
		pack.addProvider((out, reg) -> new ModTagProviders.Items(out, reg, blockTags));
		pack.addProvider(ModLanguageProvider::new);
		pack.addProvider(ModRecipeProvider::new);
	}
}
