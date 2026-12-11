package com.family.fantasydimensions.boss;

import com.family.fantasydimensions.combat.SpellElement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Ancient Altar stands in the middle of every boss arena (and can be crafted). Using a summoning sigil on
 * it calls that sigil's boss after a short ritual. Only one boss per altar at a time.
 */
public class AltarBlock extends Block {
	public AltarBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
		BlockHitResult hit) {
		if (!(stack.getItem() instanceof SigilItem sigil)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (level instanceof ServerLevel server) {
			boolean bossNear = !server.getEntitiesOfClass(Mob.class, new AABB(pos).inflate(64),
				e -> e instanceof AncientDragonEntity || e instanceof GuardianBossEntity).isEmpty();
			if (bossNear) {
				player.sendOverlayMessage(Component.translatable("message.fantasydimensions.altar_busy"));
				return InteractionResult.FAIL;
			}
			Entity boss = sigil.boss().create(server, EntitySpawnReason.TRIGGERED);
			if (boss instanceof Mob mob) {
				mob.snapTo(pos.getX() + 0.5, pos.getY() + 3, pos.getZ() + 0.5, player.getYRot() + 180F, 0F);
				mob.finalizeSpawn(server, server.getCurrentDifficultyAt(pos), EntitySpawnReason.TRIGGERED, null);
				server.addFreshEntity(mob);
				mob.setTarget(player);
			}
			server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, pos.getX() + 0.5, pos.getY() + 2, pos.getZ() + 0.5, 1, 0, 0, 0, 0);
			SpellElement.burst(server, net.minecraft.world.phys.Vec3.atCenterOf(pos).add(0, 2, 0), SpellElement.ARCANE, 200, 2.5);
			server.playSound(null, pos, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 2F, 1.2F);
			stack.consume(1, player);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		for (int i = 0; i < 2; i++) {
			double a = random.nextDouble() * Math.PI * 2;
			level.addParticle(ParticleTypes.ENCHANT, pos.getX() + 0.5 + Math.cos(a) * 1.2, pos.getY() + 1.6, pos.getZ() + 0.5 + Math.sin(a) * 1.2,
				-Math.cos(a) * 0.6, -0.4, -Math.sin(a) * 0.6);
		}
		if (random.nextInt(4) == 0) {
			level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 0, 0.03, 0);
		}
	}
}
