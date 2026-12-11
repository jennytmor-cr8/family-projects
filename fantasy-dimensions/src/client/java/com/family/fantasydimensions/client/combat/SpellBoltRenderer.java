package com.family.fantasydimensions.client.combat;

import com.family.fantasydimensions.FantasyDimensions;
import com.family.fantasydimensions.combat.SpellBoltEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

/** Draws a spell as two glowing, counter-spinning star-orbs facing the camera, coloured by its element. */
public class SpellBoltRenderer extends EntityRenderer<SpellBoltEntity, SpellBoltRenderer.State> {
	private static final Identifier TEXTURE = FantasyDimensions.id("textures/entity/spell_orb.png");
	private static final RenderType RENDER_TYPE = RenderTypes.eyes(TEXTURE);

	public static class State extends EntityRenderState {
		int color = -1;
		float size = 0.5F;
	}

	public SpellBoltRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	protected int getBlockLightLevel(SpellBoltEntity entity, BlockPos pos) {
		return 15;
	}

	@Override
	public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
		float scale = s.size * 2.2F;
		pose.pushPose();
		pose.translate(0, 0.2, 0);
		pose.mulPose(camera.orientation);
		pose.pushPose();
		pose.scale(scale, scale, scale);
		pose.mulPose(Axis.ZP.rotationDegrees(s.ageInTicks * 12F));
		collector.submitCustomGeometry(pose, RENDER_TYPE, (p, buffer) -> quad(p, buffer, s.color, s.lightCoords));
		pose.popPose();
		pose.scale(scale * 0.6F, scale * 0.6F, scale * 0.6F);
		pose.mulPose(Axis.ZP.rotationDegrees(-s.ageInTicks * 20F + 45F));
		collector.submitCustomGeometry(pose, RENDER_TYPE, (p, buffer) -> quad(p, buffer, 0xFFFFFFFF, s.lightCoords));
		pose.popPose();
		super.submit(s, pose, collector, camera);
	}

	private static void quad(PoseStack.Pose pose, VertexConsumer buffer, int color, int light) {
		vertex(buffer, pose, light, -0.5F, -0.5F, 0, 1, color);
		vertex(buffer, pose, light, 0.5F, -0.5F, 1, 1, color);
		vertex(buffer, pose, light, 0.5F, 0.5F, 1, 0, color);
		vertex(buffer, pose, light, -0.5F, 0.5F, 0, 0, color);
	}

	private static void vertex(VertexConsumer b, PoseStack.Pose pose, int light, float x, float y, int u, int v, int color) {
		b.addVertex(pose, x, y, 0F).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
			.setNormal(pose, 0F, 0F, 1F);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(SpellBoltEntity e, State s, float partialTicks) {
		super.extractRenderState(e, s, partialTicks);
		s.color = 0xFF000000 | e.element().color();
		s.size = e.size();
	}
}
