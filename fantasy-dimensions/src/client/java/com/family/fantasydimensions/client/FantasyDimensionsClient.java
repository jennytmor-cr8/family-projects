package com.family.fantasydimensions.client;

import com.family.fantasydimensions.FantasyDimensions;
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
		com.family.fantasydimensions.client.combat.SpiritRenderer.registerLayer();
		EntityRendererRegistry.register(com.family.fantasydimensions.combat.ModCombat.SPIRIT_MINION,
			com.family.fantasydimensions.client.combat.SpiritRenderer::new);
		EntityRendererRegistry.register(com.family.fantasydimensions.combat.ModCombat.SPELL_BOLT,
			com.family.fantasydimensions.client.combat.SpellBoltRenderer::new);

		breathKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.fantasydimensions.dragon_breath",
			InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY));
		abilityKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.fantasydimensions.dragon_ability",
			InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY));
		ClientTickEvents.END_CLIENT_TICK.register(FantasyDimensionsClient::tick);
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
