package com.family.fantasydimensions.combat;

import com.family.fantasydimensions.FantasyDimensions;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;

/** The five armor sets. Wearing all four pieces of one set gives its set bonus. */
public enum ArmorSet {
	MOONSILVER("moonsilver", "Moonsilver", 20, 2, 3, 6, 2, 0F, 0F, 12, SoundEvents.ARMOR_EQUIP_IRON,
		"Moonlit Step: jump higher and never take fall damage below 8 blocks"),
	INFERNAL("infernal_knight", "Infernal Knight", 30, 3, 6, 8, 3, 2F, 0F, 12, SoundEvents.ARMOR_EQUIP_NETHERITE,
		"Heart of Embers: immune to fire and lava, hits ignite attackers"),
	FROST("frost_knight", "Frost Knight", 30, 3, 6, 8, 3, 2F, 0F, 12, SoundEvents.ARMOR_EQUIP_DIAMOND,
		"Winter's Crown: freeze water as you walk, immune to freezing, attackers are slowed"),
	VOID("void_knight", "Void Knight", 34, 3, 6, 8, 3, 2.5F, 0.05F, 15, SoundEvents.ARMOR_EQUIP_NETHERITE,
		"Starless Sight: night vision, and you glide gently instead of falling into the void"),
	DRAGONSCALE("dragonscale", "Dragonscale", 40, 3, 7, 9, 3, 3.5F, 0.15F, 18, SoundEvents.ARMOR_EQUIP_DIAMOND,
		"Dragon's Blood: fire immune, extra strength and health regeneration");

	private final String id;
	private final String displayName;
	private final ArmorMaterial material;
	private final String bonus;

	ArmorSet(String id, String displayName, int durability, int boots, int legs, int chest, int helm, float toughness, float knockback,
		int enchant, Holder<SoundEvent> sound, String bonus) {
		this.id = id;
		this.displayName = displayName;
		this.bonus = bonus;
		Map<ArmorType, Integer> defense = new EnumMap<>(ArmorType.class);
		defense.put(ArmorType.BOOTS, boots);
		defense.put(ArmorType.LEGGINGS, legs);
		defense.put(ArmorType.CHESTPLATE, chest);
		defense.put(ArmorType.HELMET, helm);
		defense.put(ArmorType.BODY, chest + 3);
		this.material = new ArmorMaterial(durability, defense, enchant, sound, toughness, knockback,
			TagKey.create(Registries.ITEM, FantasyDimensions.id(id + "_repair")),
			ResourceKey.create(EquipmentAssets.ROOT_ID, FantasyDimensions.id(id)));
	}

	public String id() {
		return id;
	}

	public String displayName() {
		return displayName;
	}

	public ArmorMaterial material() {
		return material;
	}

	public ResourceKey<EquipmentAsset> asset() {
		return material.assetId();
	}

	public String bonus() {
		return bonus;
	}

	/** Pieces of each set, filled in by ModCombat. */
	public final Map<ArmorType, Item> pieces = new EnumMap<>(ArmorType.class);

	public boolean wornBy(net.minecraft.world.entity.LivingEntity e) {
		for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
			if (!pieces.containsValue(e.getItemBySlot(slot).getItem())) {
				return false;
			}
		}
		return true;
	}

	public static ArmorSet fullSet(net.minecraft.world.entity.LivingEntity e) {
		for (ArmorSet set : values()) {
			if (set.wornBy(e)) {
				return set;
			}
		}
		return null;
	}

	/** Called every server tick for each player wearing a full set. Effects refresh every second. */
	public void tick(ServerPlayer player, ServerLevel level) {
		boolean second = player.tickCount % 20 == 0;
		switch (this) {
			case MOONSILVER -> {
				if (second) {
					player.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 60, 1, true, false, true));
				}
				if (player.fallDistance > 0 && player.fallDistance < 8) {
					player.resetFallDistance();
				}
			}
			case INFERNAL -> {
				if (second) {
					player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, true, false, true));
				}
			}
			case FROST -> {
				player.setTicksFrozen(0);
				if (player.onGround() && !player.isSpectator()) {
					BlockPos base = player.blockPosition().below();
					for (BlockPos p : BlockPos.betweenClosed(base.offset(-2, 0, -2), base.offset(2, 0, 2))) {
						if (p.distSqr(base) <= 5 && level.getFluidState(p).is(Fluids.WATER) && level.getFluidState(p).isSource()
							&& level.getBlockState(p).is(Blocks.WATER) && level.isEmptyBlock(p.above())) {
							level.setBlockAndUpdate(p, Blocks.FROSTED_ICE.defaultBlockState());
							level.scheduleTick(p, Blocks.FROSTED_ICE, 60 + player.getRandom().nextInt(60));
						}
					}
				}
			}
			case VOID -> {
				if (second) {
					player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 0, true, false, true));
				}
				if (player.fallDistance > 6 && player.getDeltaMovement().y < -0.5 && !player.getAbilities().flying) {
					player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40, 0, true, true, true));
				}
			}
			case DRAGONSCALE -> {
				if (second) {
					player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, true, false, true));
					player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 60, 0, true, false, true));
					if (player.tickCount % 100 == 0 && player.getHealth() < player.getMaxHealth()) {
						player.heal(1F);
					}
				}
			}
		}
	}

	/** When a full-set wearer is hit by a creature. */
	public void onHurtBy(ServerPlayer player, net.minecraft.world.entity.LivingEntity attacker) {
		switch (this) {
			case INFERNAL -> attacker.igniteForSeconds(4);
			case FROST -> SpellElement.FROST.apply(attacker, player, 1F);
			case VOID -> attacker.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0), player);
			default -> {
			}
		}
	}
}
