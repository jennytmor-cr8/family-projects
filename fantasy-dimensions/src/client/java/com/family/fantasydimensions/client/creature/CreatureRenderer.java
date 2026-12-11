package com.family.fantasydimensions.client.creature;

import com.family.fantasydimensions.FantasyDimensions;
import com.family.fantasydimensions.client.model.JsonModels;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

/** Renders any realm creature from its JSON model, base texture and emissive glow texture. */
public class CreatureRenderer<T extends Mob> extends MobRenderer<T, CreatureRenderState, CreatureModel> {
	private final Identifier texture;
	private final Identifier glow;

	public CreatureRenderer(EntityRendererProvider.Context context, String name, CreatureProfile profile, float shadow) {
		super(context, new CreatureModel(context.bakeLayer(layer(name)), profile, JsonModels.parents(name)), shadow);
		texture = FantasyDimensions.id("textures/entity/creature/" + name + ".png");
		glow = FantasyDimensions.id("textures/entity/creature/" + name + "_glow.png");
		addLayer(new RenderLayer<>(this) {
			@Override
			public void submit(PoseStack pose, SubmitNodeCollector collector, int light, CreatureRenderState s, float yRot, float xRot) {
				collector.order(1).submitModel(getParentModel(), s, pose, RenderTypes.eyes(glow), light, OverlayTexture.NO_OVERLAY,
					-1, null, s.outlineColor, null);
			}
		});
	}

	public static ModelLayerLocation layer(String name) {
		return new ModelLayerLocation(FantasyDimensions.id(name), "main");
	}

	public static void registerLayer(String name) {
		ModelLayerRegistry.registerModelLayer(layer(name), () -> JsonModels.load(name));
	}

	@Override
	public Identifier getTextureLocation(CreatureRenderState s) {
		return texture;
	}

	@Override
	public CreatureRenderState createRenderState() {
		return new CreatureRenderState();
	}

	@Override
	public void extractRenderState(T e, CreatureRenderState s, float partialTicks) {
		super.extractRenderState(e, s, partialTicks);
		s.attackAnim = e.getAttackAnim(partialTicks);
		s.airborne = !e.onGround();
		s.aggressive = e.isAggressive();
	}
}
