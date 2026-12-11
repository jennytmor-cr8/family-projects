package com.family.fantasydimensions;

import com.family.fantasydimensions.registry.ModAttachments;
import com.family.fantasydimensions.registry.ModBlocks;
import com.family.fantasydimensions.registry.ModCreativeTabs;
import com.family.fantasydimensions.registry.ModItems;
import com.family.fantasydimensions.world.ModWorldgen;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FantasyDimensions implements ModInitializer {
	public static final String MOD_ID = "fantasydimensions";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		com.family.fantasydimensions.registry.ModSounds.init();
		ModBlocks.init();
		com.family.fantasydimensions.dragon.ModDragons.init();
		com.family.fantasydimensions.combat.ModCombat.init();
		com.family.fantasydimensions.creature.ModCreatures.init();
		com.family.fantasydimensions.boss.ModBosses.init();
		com.family.fantasydimensions.machine.ModMachines.init();
		com.family.fantasydimensions.bestiary.Bestiary.init();
		com.family.fantasydimensions.registry.ModAdvancements.init();
		ModItems.init();
		ModCreativeTabs.init();
		ModAttachments.init();
		ModWorldgen.init();
		net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback.EVENT.register(
			(dispatcher, registryAccess, environment) -> com.family.fantasydimensions.command.RealmCommand.register(dispatcher));
		LOGGER.info("Fantasy Dimensions loaded");
	}
}
