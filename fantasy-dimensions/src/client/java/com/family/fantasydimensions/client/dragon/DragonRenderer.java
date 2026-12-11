package com.family.fantasydimensions.client.dragon;

import com.family.fantasydimensions.FantasyDimensions;
import com.family.fantasydimensions.client.model.JsonModels;
import com.family.fantasydimensions.dragon.DragonArmorItem;
import com.family.fantasydimensions.dragon.DragonElement;
import com.family.fantasydimensions.dragon.DragonEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class DragonRenderer extends MobRenderer<DragonEntity, DragonRenderState, DragonModel> {
	public static final Map<String, ModelLayerLocation> LAYERS = new HashMap<>();
	public static final Map<String, ModelLayerLocation> ARMOR_LAYERS = new HashMap<>();

	private final String kind;
	private final Identifier texture;
	private final Identifier glow;
	private final Identifier saddle;

	public DragonRenderer(EntityRendererProvider.Context context, String kind) {
		super(context, new DragonModel(context.bakeLayer(LAYERS.get(kind))), 1.2F);
		this.kind = kind;
		this.texture = FantasyDimensions.id("textures/entity/dragon/" + kind + ".png");
		this.glow = FantasyDimensions.id("textures/entity/dragon/" + kind + "_glow.png");
		this.saddle = FantasyDimensions.id("textures/entity/dragon/saddle_" + kind + ".png");
		DragonModel armorModel = new DragonModel(context.bakeLayer(ARMOR_LAYERS.get(kind)));
		addLayer(new SaddleLayer(this));
		addLayer(new ArmorLayer(this, armorModel));
		addLayer(new GlowLayer(this));
	}

	/** Registers the base and armour model layers for one dragon kind (e.g. "fire" or "ancient_inferno"). */
	public static void registerLayers(String kind) {
		ModelLayerLocation base = new ModelLayerLocation(FantasyDimensions.id("dragon_" + kind), "main");
		ModelLayerLocation armor = new ModelLayerLocation(FantasyDimensions.id("dragon_" + kind), "armor");
		LAYERS.put(kind, base);
		ARMOR_LAYERS.put(kind, armor);
		ModelLayerRegistry.registerModelLayer(base, () -> JsonModels.load("dragon_" + kind));
		ModelLayerRegistry.registerModelLayer(armor, () -> JsonModels.load("dragon_" + kind, 0.3F));
	}

	@Override
	public Identifier getTextureLocation(DragonRenderState state) {
		return texture;
	}

	@Override
	public DragonRenderState createRenderState() {
		return new DragonRenderState();
	}

	@Override
	public void extractRenderState(DragonEntity dragon, DragonRenderState s, float partialTicks) {
		super.extractRenderState(dragon, s, partialTicks);
		s.element = dragon.element();
		s.stage = dragon.stage();
		s.flying = dragon.isFlying();
		s.breathing = dragon.isBreathing();
		s.sitting = dragon.isInSittingPose();
		s.saddled = dragon.isSaddled();
		s.ridden = dragon.isVehicle();
		ItemStack armor = dragon.getItemBySlot(EquipmentSlot.BODY);
		s.armor = armor.getItem() instanceof DragonArmorItem a ? a.material() : null;
		s.verticalSpeed = (float) dragon.getDeltaMovement().y;
		s.turnRate = Mth.wrapDegrees(dragon.getYRot() - dragon.yRotO);
		s.attackAnim = dragon.getAttackAnim(partialTicks);
	}

	@Override
	protected float getShadowRadius(DragonRenderState state) {
		return state.flying ? 0.6F * state.scale : 1.1F * state.scale;
	}

	private class SaddleLayer extends RenderLayer<DragonRenderState, DragonModel> {
		SaddleLayer(DragonRenderer parent) {
			super(parent);
		}

		@Override
		public void submit(PoseStack pose, SubmitNodeCollector collector, int light, DragonRenderState s, float yRot, float xRot) {
			if (s.saddled && !s.isInvisible) {
				renderColoredCutoutModel(getParentModel(), saddle, pose, collector, light, s, -1, 1);
			}
		}
	}

	private class ArmorLayer extends RenderLayer<DragonRenderState, DragonModel> {
		private final DragonModel armorModel;
		private final Map<String, Identifier> textures = new HashMap<>();

		ArmorLayer(DragonRenderer parent, DragonModel armorModel) {
			super(parent);
			this.armorModel = armorModel;
		}

		@Override
		public void submit(PoseStack pose, SubmitNodeCollector collector, int light, DragonRenderState s, float yRot, float xRot) {
			if (s.armor != null && !s.isInvisible) {
				Identifier tex = textures.computeIfAbsent(s.armor,
					m -> FantasyDimensions.id("textures/entity/dragon/armor_" + m + "_" + kind + ".png"));
				renderColoredCutoutModel(armorModel, tex, pose, collector, light, s, -1, 2);
			}
		}
	}

	private class GlowLayer extends RenderLayer<DragonRenderState, DragonModel> {
		GlowLayer(DragonRenderer parent) {
			super(parent);
		}

		@Override
		public void submit(PoseStack pose, SubmitNodeCollector collector, int light, DragonRenderState s, float yRot, float xRot) {
			if (!s.isInvisible) {
				collector.order(3).submitModel(getParentModel(), s, pose, RenderTypes.eyes(glow), light, OverlayTexture.NO_OVERLAY,
					s.outlineColor, null);
			}
		}
	}

	public static Map<DragonElement, String> elementKinds() {
		Map<DragonElement, String> m = new EnumMap<>(DragonElement.class);
		for (DragonElement e : DragonElement.values()) {
			m.put(e, e.id());
		}
		return m;
	}
}
