package com.family.fantasydimensions.client.datagen;

import com.family.fantasydimensions.client.datagen.lang.ExtraLang;
import com.family.fantasydimensions.registry.BlockInfo;
import com.family.fantasydimensions.registry.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

public class ModLanguageProvider extends FabricLanguageProvider {
	public ModLanguageProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, "en_us", registries);
	}

	@Override
	public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder builder) {
		for (BlockInfo info : BlockInfo.all()) {
			builder.add(info.block, info.name);
		}
		ModItems.NAMES.forEach(builder::add);
		com.family.fantasydimensions.creature.ModCreatures.NAMES.forEach((type, name) -> builder.add(type.getDescriptionId(), name));
		ExtraLang.add(builder::add);
	}
}
