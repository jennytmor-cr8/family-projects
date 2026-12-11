package com.family.fantasydimensions.combat;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** A magic staff. What it casts depends on its family; the gem colour decides the element. */
public class StaffItem extends Item {
	private final StaffFamily family;
	private final SpellElement element;
	private final float power;
	private final String variant;

	public StaffItem(StaffFamily family, String variant, SpellElement element, float power, Properties properties) {
		super(properties);
		this.family = family;
		this.variant = variant;
		this.element = element;
		this.power = power;
	}

	public StaffFamily family() {
		return family;
	}

	public SpellElement element() {
		return element;
	}

	public String variant() {
		return variant;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (player.getCooldowns().isOnCooldown(stack)) {
			return InteractionResult.PASS;
		}
		if (level instanceof ServerLevel server) {
			if (!cast(server, player)) {
				return InteractionResult.FAIL;
			}
			stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
			player.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(this));
		}
		player.getCooldowns().addCooldown(stack, family.cooldown());
		player.swing(hand, true);
		return InteractionResult.SUCCESS;
	}

	/** Casts the spell server-side. */
	public boolean cast(ServerLevel level, Player player) {
		switch (family) {
			case GEMWOOD -> {
				shoot(level, player, SpellBoltEntity.create(level, player, element, 4 * power, 0.35F), 1.6F, 0F);
				Magic.sound(level, player, com.family.fantasydimensions.registry.ModSounds.STAFF_CAST, 1F, 1.1F);
			}
			case LANTERN -> {
				shoot(level, player, SpellBoltEntity.create(level, player, element, 5 * power, 0.45F).homing(), 1.0F, 0F);
				Magic.sound(level, player, com.family.fantasydimensions.registry.ModSounds.STAFF_CAST, 0.8F, 0.9F);
			}
			case TIDEHOOK -> {
				shoot(level, player, SpellBoltEntity.create(level, player, element, 8 * power, 0.7F).splash(3F), 1.2F, 0F);
				Magic.sound(level, player, element == SpellElement.FIRE ? SoundEvents.BLAZE_SHOOT : SoundEvents.TRIDENT_RIPTIDE_1.value(), 1F, 1.1F);
			}
			case SNOWFLAKE -> {
				for (int i = -2; i <= 2; i++) {
					shoot(level, player, SpellBoltEntity.create(level, player, element, 3.5F * power, 0.25F), 1.8F, i * 8F);
				}
				Magic.sound(level, player, com.family.fantasydimensions.registry.ModSounds.STAFF_CAST, 1F, 1.3F);
			}
			case RUNEFRAME -> {
				LivingEntity target = Magic.lookTarget(player, 24);
				if (target == null) {
					shoot(level, player, SpellBoltEntity.create(level, player, element, 6 * power, 0.4F), 2.0F, 0F);
				} else {
					chain(level, player, target);
				}
				Magic.sound(level, player, SoundEvents.TRIDENT_THUNDER.value(), 0.5F, 1.8F);
			}
			case ORBIT -> {
				for (int i = 0; i < 2; i++) {
					SpiritMinionEntity.summon(level, player, element, 3 * power, 600);
				}
				Magic.sound(level, player, com.family.fantasydimensions.registry.ModSounds.STAFF_SUMMON, 1F, 1.1F);
			}
			case WINGSTONE -> {
				Vec3 dest = Magic.safeBlink(player, 10 + 6 * power);
				if (dest == null) {
					return false;
				}
				SpellElement.burst(level, player.position().add(0, 1, 0), element, 30, 0.4);
				Magic.line(level, player.position().add(0, 1, 0), dest.add(0, 1, 0), element);
				player.teleportTo(dest.x, dest.y, dest.z);
				player.resetFallDistance();
				player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0));
				SpellElement.burst(level, dest.add(0, 1, 0), element, 30, 0.4);
				Magic.sound(level, player, com.family.fantasydimensions.registry.ModSounds.MAGIC_TELEPORT, 1F, 1.1F);
			}
			case PHIAL -> {
				AABB box = player.getBoundingBox().inflate(8);
				for (LivingEntity ally : level.getEntitiesOfClass(LivingEntity.class, box,
					e -> e == player || e.isAlliedTo(player) || (e instanceof TamableAnimal t && t.isOwnedBy(player))
						|| (e instanceof Player p && p != player && !player.canHarmPlayer(p)))) {
					bless(ally);
					SpellElement.burst(level, ally.position().add(0, 1, 0), element, 16, 0.5);
				}
				Magic.ring(level, player.position(), 8, element, 64);
				Magic.sound(level, player, com.family.fantasydimensions.registry.ModSounds.STAFF_SHIELD, 1F, 1.1F);
			}
		}
		return true;
	}

	private void bless(LivingEntity e) {
		int t = (int) (300 * power);
		switch (variant) {
			case "lime" -> {
				e.heal(6 * power);
				e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, t / 2, 1));
			}
			case "pink" -> {
				e.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, t, 1));
				e.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, t / 2, 0));
			}
			default -> {
				e.addEffect(new MobEffectInstance(MobEffects.SPEED, t, 1));
				e.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, t, 1));
			}
		}
	}

	private void chain(ServerLevel level, Player player, LivingEntity first) {
		java.util.Set<LivingEntity> hit = new java.util.HashSet<>();
		LivingEntity current = first;
		Vec3 from = player.getEyePosition();
		for (int i = 0; i < 5 && current != null; i++) {
			hit.add(current);
			Vec3 to = current.getBoundingBox().getCenter();
			Magic.line(level, from, to, element);
			current.hurtServer(level, level.damageSources().indirectMagic(player, player), (i == 0 ? 7 : 5) * power);
			element.apply(current, player, 0.8F);
			from = to;
			LivingEntity c = current;
			current = Magic.foesAround(level, player, c.position(), 6).stream().filter(e -> !hit.contains(e))
				.min(java.util.Comparator.comparingDouble(c::distanceToSqr)).orElse(null);
		}
	}

	private static void shoot(ServerLevel level, Player player, SpellBoltEntity bolt, float speed, float yawOffset) {
		bolt.shootFromRotation(player, player.getXRot(), player.getYRot() + yawOffset, 0F, speed, 0.5F);
		level.addFreshEntity(bolt);
	}

	@Override
	@SuppressWarnings("deprecation")
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
		out.accept(Component.translatable("staff.fantasydimensions." + family.id()).withStyle(ChatFormatting.AQUA));
		out.accept(Component.translatable("element.fantasydimensions." + element.name().toLowerCase())
			.withStyle(s -> s.withColor(element.color())));
	}
}
