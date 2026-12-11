package com.family.fantasydimensions.client.creature;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

/**
 * One model class for all the realm's creatures. It animates whichever named parts a creature has
 * (heads, two or four legs, arms, wings with tips, tails, capes, ears), using the creature's
 * {@link CreatureProfile} for rhythm, so each mob moves in its own way.
 */
public class CreatureModel extends EntityModel<CreatureRenderState> {
	private final CreatureProfile profile;
	private final java.util.Map<String, String> parents;
	private final ModelPart body;
	private final @Nullable ModelPart head;
	private final @Nullable ModelPart neck;
	private final @Nullable ModelPart legFL;
	private final @Nullable ModelPart legFR;
	private final @Nullable ModelPart legBL;
	private final @Nullable ModelPart legBR;
	private final @Nullable ModelPart legL;
	private final @Nullable ModelPart legR;
	private final @Nullable ModelPart armL;
	private final @Nullable ModelPart armR;
	private final @Nullable ModelPart wingL;
	private final @Nullable ModelPart wingR;
	private final @Nullable ModelPart wingTipL;
	private final @Nullable ModelPart wingTipR;
	private final @Nullable ModelPart tail;
	private final @Nullable ModelPart tail2;
	private final @Nullable ModelPart cape;
	private final @Nullable ModelPart earL;
	private final @Nullable ModelPart earR;
	private final @Nullable ModelPart staff;

	public CreatureModel(ModelPart root, CreatureProfile profile, java.util.Map<String, String> parents) {
		super(root, profile.translucent() ? (java.util.function.Function<net.minecraft.resources.Identifier, net.minecraft.client.renderer.rendertype.RenderType>) RenderTypes::entityTranslucent : (java.util.function.Function<net.minecraft.resources.Identifier, net.minecraft.client.renderer.rendertype.RenderType>) RenderTypes::entityCutout);
		this.profile = profile;
		this.parents = parents;
		body = root.getChild("body");
		head = find(root, "head");
		neck = find(root, "neck");
		legFL = find(root, "leg_fl");
		legFR = find(root, "leg_fr");
		legBL = find(root, "leg_bl");
		legBR = find(root, "leg_br");
		legL = find(root, "leg_left");
		legR = find(root, "leg_right");
		armL = find(root, "arm_left");
		armR = find(root, "arm_right");
		wingL = find(root, "wing_left");
		wingR = find(root, "wing_right");
		wingTipL = find(root, "wing_left_tip");
		wingTipR = find(root, "wing_right_tip");
		tail = find(root, "tail");
		tail2 = find(root, "tail2");
		cape = find(root, "cape");
		earL = find(root, "ear_left");
		earR = find(root, "ear_right");
		staff = find(root, "staff");
	}

	private @Nullable ModelPart find(ModelPart root, String name) {
		if (!parents.containsKey(name)) {
			return null;
		}
		String parent = parents.get(name);
		ModelPart owner = parent == null ? root : find(root, parent);
		return owner == null ? null : owner.getChild(name);
	}

	@Override
	public void setupAnim(CreatureRenderState s) {
		super.setupAnim(s);
		float t = s.ageInTicks;
		float pos = s.walkAnimationPos;
		float speed = Mth.clamp(s.walkAnimationSpeed, 0, 1);
		float swing = Mth.cos(pos * 0.6662F) * speed * profile.stride();
		float attack = s.attackAnim > 0 ? Mth.sin(s.attackAnim * Mth.PI) : 0;

		ModelPart look = head != null ? head : null;
		if (look != null) {
			look.yRot += s.yRot * Mth.DEG_TO_RAD * (neck != null ? 0.6F : 1.0F);
			look.xRot += s.xRot * Mth.DEG_TO_RAD * (neck != null ? 0.6F : 1.0F);
		}
		if (neck != null) {
			neck.yRot += s.yRot * Mth.DEG_TO_RAD * 0.4F;
			neck.xRot += s.xRot * Mth.DEG_TO_RAD * 0.4F + Mth.sin(t * 0.05F) * 0.03F;
		}

		// Four legs: diagonal pairs move together.
		rotX(legFL, swing);
		rotX(legBR, swing);
		rotX(legFR, -swing);
		rotX(legBL, -swing);
		// Two legs plus arms that swing against them.
		rotX(legL, swing);
		rotX(legR, -swing);
		if (armL != null && armR != null) {
			float idle = Mth.sin(t * 0.08F) * 0.05F;
			armL.xRot += -swing * 0.8F + idle;
			armR.xRot += swing * 0.8F - idle;
			armL.zRot += -Mth.cos(t * 0.09F) * 0.04F - 0.03F;
			armR.zRot += Mth.cos(t * 0.09F) * 0.04F + 0.03F;
			if (s.aggressive && profile.hover()) {
				armR.xRot -= 0.9F;
				armL.xRot -= 0.5F;
			}
			armL.xRot -= attack * 1.8F;
			armR.xRot -= attack * 1.8F;
		}

		// Wings: flap harder when airborne.
		if (wingL != null && wingR != null) {
			float amp = profile.flapAmp() * (s.airborne || profile.hover() ? 1.0F : 0.3F);
			float beat = Mth.sin(t * profile.flapSpeed()) * amp;
			wingL.zRot += beat;
			wingR.zRot -= beat;
			if (wingTipL != null && wingTipR != null) {
				float tip = Mth.sin(t * profile.flapSpeed() - 0.9F) * amp * 0.8F;
				wingTipL.zRot += tip;
				wingTipR.zRot -= tip;
			}
		}

		if (profile.hover()) {
			body.y += Mth.sin(t * 0.1F) * 1.2F;
			body.xRot += speed * 0.25F;
		} else if (speed > 0.05F) {
			body.y += Math.abs(Mth.sin(pos * 0.6662F)) * -0.6F * speed;
		}

		if (tail != null) {
			tail.yRot += Mth.sin(t * 0.12F) * profile.tailSway() + swing * 0.2F;
			tail.xRot += Mth.sin(t * 0.08F) * profile.tailSway() * 0.3F;
		}
		if (tail2 != null) {
			tail2.yRot += Mth.sin(t * 0.12F - 0.8F) * profile.tailSway() * 1.2F;
			tail2.xRot += Mth.sin(t * 0.1F - 0.8F) * profile.tailSway() * 0.4F;
		}
		if (cape != null) {
			cape.xRot += 0.05F + speed * 0.5F + Mth.sin(t * 0.07F) * 0.05F;
		}
		if (earL != null && earR != null) {
			float twitch = (t % 90) < 6 ? Mth.sin(t * 1.5F) * 0.25F : 0;
			earL.zRot += twitch;
			earR.zRot -= twitch * 0.6F;
		}
		if (staff != null) {
			staff.yRot += Mth.sin(t * 0.05F) * 0.1F;
		}
	}

	private static void rotX(@Nullable ModelPart part, float angle) {
		if (part != null) {
			part.xRot += angle;
		}
	}
}
