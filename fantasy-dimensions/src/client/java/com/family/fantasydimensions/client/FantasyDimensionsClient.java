package com.family.fantasydimensions.client;

import com.family.fantasydimensions.FantasyDimensions;
import com.family.fantasydimensions.client.creature.CreatureProfile;
import com.family.fantasydimensions.client.creature.CreatureRenderer;
import com.family.fantasydimensions.client.dragon.DragonRenderer;
import com.family.fantasydimensions.client.dragon.DragonScreen;
import com.family.fantasydimensions.dragon.DragonElement;
import com.family.fantasydimensions.dragon.DragonEntity;
import com.family.fantasydimensions.dragon.ModDragons;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import org.lwjgl.glfw.GLFW;

public class FantasyDimensionsClient implements ClientModInitializer {
	public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(FantasyDimensions.id("dragons"));
	public static KeyMapping breathKey;
	public static KeyMapping abilityKey;
	private static boolean breathing;

	@Override
	public void onInitializeClient() {
		for (DragonElement e : DragonElement.values()) {
			DragonRenderer.registerLayers(e.id());
			EntityRendererRegistry.register(ModDragons.typeFor(e), ctx -> new DragonRenderer(ctx, e.id()));
		}
		MenuScreens.register(ModDragons.DRAGON_MENU, DragonScreen::new);
		com.family.fantasydimensions.bestiary.BestiaryItem.opener = () -> net.minecraft.client.Minecraft.getInstance().gui
			.setScreen(new com.family.fantasydimensions.client.bestiary.BestiaryScreen());
		MenuScreens.register(com.family.fantasydimensions.machine.ModMachines.INFUSER_MENU, com.family.fantasydimensions.client.machine.InfuserScreen::new);
		com.family.fantasydimensions.client.combat.SpiritRenderer.registerLayer();
		EntityRendererRegistry.register(com.family.fantasydimensions.combat.ModCombat.SPIRIT_MINION,
			com.family.fantasydimensions.client.combat.SpiritRenderer::new);
		EntityRendererRegistry.register(com.family.fantasydimensions.combat.ModCombat.SPELL_BOLT,
			com.family.fantasydimensions.client.combat.SpellBoltRenderer::new);

		registerCreatures();

		breathKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.fantasydimensions.dragon_breath",
			InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY));
		abilityKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.fantasydimensions.dragon_ability",
			InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY));
		ClientTickEvents.END_CLIENT_TICK.register(FantasyDimensionsClient::tick);
	}

	private static void registerCreatures() {
		creature(com.family.fantasydimensions.creature.ModCreatures.LUMIFAWN, "lumifawn", CreatureProfile.LUMIFAWN, 0.5F);
		creature(com.family.fantasydimensions.creature.ModCreatures.SKY_RAY, "sky_ray", CreatureProfile.SKY_RAY, 0.8F);
		creature(com.family.fantasydimensions.creature.ModCreatures.GLIMMER_MOTH, "glimmer_moth", CreatureProfile.GLIMMER_MOTH, 0.2F);
		creature(com.family.fantasydimensions.creature.ModCreatures.CRYSTAL_GOLEM, "crystal_golem", CreatureProfile.GOLEM, 0.7F);
		creature(com.family.fantasydimensions.creature.ModCreatures.EMBER_IMP, "ember_imp", CreatureProfile.EMBER_IMP, 0.35F);
		creature(com.family.fantasydimensions.creature.ModCreatures.SHADE_WRAITH, "shade_wraith", CreatureProfile.SHADE_WRAITH, 0.4F);
		creature(com.family.fantasydimensions.creature.ModCreatures.FROST_WOLF, "frost_wolf", CreatureProfile.FROST_WOLF, 0.5F);
		creature(com.family.fantasydimensions.creature.ModCreatures.RUIN_SENTINEL, "ruin_sentinel", CreatureProfile.SENTINEL, 0.7F);
		creature(com.family.fantasydimensions.boss.ModBosses.CRYSTAL_COLOSSUS, "crystal_colossus", CreatureProfile.COLOSSUS, 1.0F);
		creature(com.family.fantasydimensions.boss.ModBosses.ARCHMAGE_VEYL, "archmage_veyl", CreatureProfile.ARCHMAGE, 0.5F);
		com.family.fantasydimensions.boss.ModBosses.ANCIENT_DRAGONS.forEach((element, type) -> {
			String kind = "ancient_" + switch (element) {
				case FIRE -> "inferno";
				case ICE -> "glacier";
				case LIGHTNING -> "tempest";
				case WATER -> "abyss";
			};
			DragonRenderer.registerLayers(kind);
			EntityRendererRegistry.register(type, ctx -> new DragonRenderer(ctx, kind));
		});
	}

	private static <T extends net.minecraft.world.entity.Mob> void creature(net.minecraft.world.entity.EntityType<T> type, String name,
		CreatureProfile profile, float shadow) {
		CreatureRenderer.registerLayer(name);
		EntityRendererRegistry.register(type, ctx -> new CreatureRenderer<>(ctx, name, profile, shadow));
	}

	private static void tick(Minecraft client) {
		if (client.player == null) {
			return;
		}
		boolean riding = client.player.getVehicle() instanceof DragonEntity d && d.getControllingPassenger() == client.player;
		boolean wantBreath = riding && breathKey.isDown();
		if (wantBreath != breathing) {
			breathing = wantBreath;
			ClientPlayNetworking.send(new ModDragons.DragonControlPayload(wantBreath ? 0 : 1));
		}
		while (abilityKey.consumeClick()) {
			if (riding) {
				ClientPlayNetworking.send(new ModDragons.DragonControlPayload(2));
			}
		}
	}
}
