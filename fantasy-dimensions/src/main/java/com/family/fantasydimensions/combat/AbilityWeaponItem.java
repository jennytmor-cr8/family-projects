package com.family.fantasydimensions.combat;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** A named weapon (sword, greatsword, axe, hammer, spear, scepter) with an on-hit effect and a right-click ability. */
public class AbilityWeaponItem extends Item {
	private final WeaponAbility ability;
	private final float power;

	public AbilityWeaponItem(WeaponAbility ability, float power, Properties properties) {
		super(properties);
		this.ability = ability;
		this.power = power;
	}

	public WeaponAbility ability() {
		return ability;
	}

	@Override
	public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		super.hurtEnemy(stack, target, attacker);
		ability.onHit(target, attacker);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (player.getCooldowns().isOnCooldown(stack)) {
			return InteractionResult.PASS;
		}
		if (level instanceof ServerLevel server) {
			if (!ability.use(server, player, power)) {
				return InteractionResult.FAIL;
			}
			stack.hurtAndBreak(2, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
			player.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(this));
		}
		player.getCooldowns().addCooldown(stack, ability.cooldown());
		player.swing(hand, true);
		return InteractionResult.SUCCESS;
	}

	@Override
	@SuppressWarnings("deprecation")
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
		out.accept(Component.translatable("ability.fantasydimensions." + ability.name().toLowerCase()).withStyle(ChatFormatting.AQUA));
		out.accept(Component.translatable("tooltip.fantasydimensions.right_click_ability").withStyle(ChatFormatting.DARK_GRAY));
	}
}
