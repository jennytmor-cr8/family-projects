package com.family.fantasydimensions.dragon;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public class DragonEggBlockEntity extends BlockEntity {
	/** Ticks to hatch at warmth 1 (next to a heat source). An incubator (warmth 4) needs a quarter of it. */
	public static final int HATCH_TIME = 14400;

	private @Nullable DragonGenes genes;
	private @Nullable UUID owner;
	private int heat;

	public DragonEggBlockEntity(BlockPos pos, BlockState state) {
		super(ModDragons.DRAGON_EGG_BE, pos, state);
	}

	public void setOwner(UUID owner) {
		this.owner = owner;
		setChanged();
	}

	public void ensureGenes(DragonElement element, RandomSource random) {
		if (genes == null) {
			genes = DragonGenes.random(element, random);
			setChanged();
		}
	}

	public float progress() {
		return Math.min(1F, heat / (float) HATCH_TIME);
	}

	/** How quickly an egg at this spot warms up: 0 = cold, 1 = near heat, 2 = nest, 4 = incubator. */
	public static int warmth(Level level, BlockPos pos) {
		BlockState below = level.getBlockState(pos.below());
		if (below.is(ModDragons.DRAGON_INCUBATOR)) {
			return 4;
		}
		if (below.is(com.family.fantasydimensions.registry.ModBlocks.DRAGON_NEST)) {
			return 2;
		}
		for (BlockPos p : BlockPos.betweenClosed(pos.offset(-2, -1, -2), pos.offset(2, 1, 2))) {
			BlockState s = level.getBlockState(p);
			if (s.is(BlockTags.FIRE) || s.is(Blocks.LAVA) || s.is(Blocks.MAGMA_BLOCK) || s.is(BlockTags.CAMPFIRES)
				|| s.is(com.family.fantasydimensions.registry.ModBlocks.EMBERSTONE)) {
				return 1;
			}
		}
		return 0;
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, DragonEggBlockEntity egg) {
		if (level.getGameTime() % 20 != 0) {
			return;
		}
		int w = warmth(level, pos);
		if (w == 0) {
			return;
		}
		egg.heat += 20 * w;
		egg.setChanged();
		int cracks = egg.progress() > 0.85F ? 2 : egg.progress() > 0.55F ? 1 : 0;
		if (state.getValue(DragonEggBlock.CRACKS) != cracks) {
			level.setBlockAndUpdate(pos, state.setValue(DragonEggBlock.CRACKS, cracks));
			level.playSound(null, pos, com.family.fantasydimensions.registry.ModSounds.DRAGON_EGG_CRACK, SoundSource.BLOCKS, 0.8F, 1.0F);
		}
		if (egg.heat >= HATCH_TIME && level instanceof ServerLevel server) {
			egg.hatch(server, pos, state);
		}
	}

	private void hatch(ServerLevel level, BlockPos pos, BlockState state) {
		DragonElement element = ((DragonEggBlock) state.getBlock()).element();
		DragonGenes g = genes != null ? genes : DragonGenes.random(element, level.getRandom());
		level.removeBlock(pos, false);
		level.playSound(null, pos, SoundEvents.SNIFFER_EGG_HATCH, SoundSource.BLOCKS, 1.2F, 0.8F);
		level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 40, 0.3, 0.3, 0.3, 0.3);
		DragonEntity dragon = ModDragons.typeFor(element).create(level, EntitySpawnReason.BREEDING);
		if (dragon == null) {
			return;
		}
		dragon.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.getRandom().nextFloat() * 360F, 0F);
		Player player = owner != null ? level.getPlayerByUUID(owner) : null;
		dragon.initFromEgg(g, player);
		if (player == null && owner != null) {
			dragon.setTame(true, false);
			dragon.setOwnerReference(net.minecraft.world.entity.EntityReference.of(owner));
			dragon.setOrder(DragonOrder.SIT);
		}
		level.addFreshEntity(dragon);
		if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
			com.family.fantasydimensions.registry.ModAdvancements.award(sp, "hatch");
		}
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		if (genes != null) {
			out.store("Genes", DragonGenes.CODEC, genes);
		}
		if (owner != null) {
			out.store("Owner", UUIDUtil.CODEC, owner);
		}
		out.putInt("Heat", heat);
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		genes = in.read("Genes", DragonGenes.CODEC).orElse(genes);
		owner = in.read("Owner", UUIDUtil.CODEC).orElse(null);
		heat = in.getIntOr("Heat", 0);
	}

	@Override
	protected void applyImplicitComponents(DataComponentGetter components) {
		super.applyImplicitComponents(components);
		DragonGenes g = components.get(ModDragons.GENES);
		if (g != null) {
			genes = g;
		}
	}

	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder components) {
		super.collectImplicitComponents(components);
		if (genes != null) {
			components.set(ModDragons.GENES, genes);
		}
	}

	@Override
	public void removeComponentsFromTag(ValueOutput output) {
		output.discard("Genes");
	}
}
