package com.family.fantasydimensions.client.combat;

import com.family.fantasydimensions.FantasyDimensions;
import com.family.fantasydimensions.client.model.JsonModels;
import com.family.fantasydimensions.combat.SpiritMinionEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public class SpiritRenderer extends MobRenderer<SpiritMinionEntity, SpiritRenderState, SpiritModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(FantasyDimensions.id("spirit_minion"), "main");
	private static final Identifier TEXTURE = FantasyDimensions.id("textures/entity/spirit_minion.png");
	private static final Identifier GLOW = FantasyDimensions.id("textures/entity/spirit_minion_glow.png");

	public SpiritRenderer(EntityRendererProvider.Context context) {
		super(context, new SpiritModel(context.bakeLayer(LAYER)), 0.3F);
		addLayer(new RenderLayer<>(this) {
			@Override
			public void submit(PoseStack pose, SubmitNodeCollector collector, int light, SpiritRenderState s, float yRot, float xRot) {
				collector.order(1).submitModel(getParentModel(), s, pose, RenderTypes.eyes(GLOW), light, OverlayTexture.NO_OVERLAY,
					s.color, null, s.outlineColor, null);
			}
		});
	}

	public static void registerLayer() {
		ModelLayerRegistry.registerModelLayer(LAYER, () -> JsonModels.load("spirit_minion"));
	}

	@Override
	protected int getBlockLightLevel(SpiritMinionEntity entity, BlockPos pos) {
		return 15;
	}

	@Override
	protected int getModelTint(SpiritRenderState s) {
		return s.color;
	}

	@Override
	public Identifier getTextureLocation(SpiritRenderState s) {
		return TEXTURE;
	}

	@Override
	public SpiritRenderState createRenderState() {
		return new SpiritRenderState();
	}

	@Override
	public void extractRenderState(SpiritMinionEntity e, SpiritRenderState s, float partialTicks) {
		super.extractRenderState(e, s, partialTicks);
		s.color = 0xDD000000 | e.element().color();
		s.attackAnim = e.getAttackAnim(partialTicks);
	}
}
