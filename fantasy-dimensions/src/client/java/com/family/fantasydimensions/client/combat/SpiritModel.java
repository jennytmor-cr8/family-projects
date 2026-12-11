package com.family.fantasydimensions.client.combat;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;

/** A hooded floating spirit: bobs, flutters its flame-wings, sways its tail and spins its halo. */
public class SpiritModel extends EntityModel<SpiritRenderState> {
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart hem;
	private final ModelPart tail;
	private final ModelPart tailTip;
	private final ModelPart armL;
	private final ModelPart armR;
	private final ModelPart wingL;
	private final ModelPart wingR;
	private final ModelPart halo;

	public SpiritModel(ModelPart root) {
		super(root, RenderTypes::entityTranslucent);
		body = root.getChild("body");
		head = body.getChild("head");
		hem = body.getChild("hem");
		tail = hem.getChild("tail");
		tailTip = tail.getChild("tail_tip");
		armL = body.getChild("arm_left");
		armR = body.getChild("arm_right");
		wingL = body.getChild("wing_left");
		wingR = body.getChild("wing_right");
		halo = head.getChild("halo");
	}

	@Override
	public void setupAnim(SpiritRenderState s) {
		super.setupAnim(s);
		float t = s.ageInTicks;
		body.y += Mth.sin(t * 0.12F) * 1.5F;
		body.xRot = 0.15F + Mth.clamp(s.walkAnimationSpeed, 0, 1) * 0.35F;
		head.yRot = s.yRot * Mth.DEG_TO_RAD;
		head.xRot = s.xRot * Mth.DEG_TO_RAD * 0.6F - 0.1F;
		hem.xRot = 0.15F + Mth.sin(t * 0.15F) * 0.12F;
		tail.xRot = 0.2F + Mth.sin(t * 0.15F - 0.8F) * 0.2F;
		tail.zRot = Mth.sin(t * 0.09F) * 0.2F;
		tailTip.xRot = 0.2F + Mth.sin(t * 0.15F - 1.6F) * 0.25F;
		float flap = Mth.sin(t * 0.6F) * 0.45F;
		wingL.yRot = -0.6F + flap;
		wingR.yRot = 0.6F - flap;
		float swing = Mth.sin(t * 0.1F) * 0.12F;
		armL.xRot = -0.2F + swing;
		armR.xRot = -0.2F - swing;
		if (s.attackAnim > 0) {
			float a = Mth.sin(s.attackAnim * Mth.PI);
			armL.xRot -= a * 1.6F;
			armR.xRot -= a * 1.6F;
		}
		halo.yRot = t * 0.08F;
	}
}
