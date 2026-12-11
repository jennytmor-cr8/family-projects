package com.family.fantasydimensions.world;

import com.family.fantasydimensions.registry.ModAttachments;
import com.family.fantasydimensions.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

/** Moves players between the Overworld (or any dimension) and the Sky Realm through Sky Gateways. */
public final class RealmTravel {
	private RealmTravel() {}

	/** The Heartland arrival plaza sits just south of the central island's middle. */
	public static final BlockPos ARRIVAL_COLUMN = new BlockPos(0, 0, 24);

	public static void useGateway(ServerPlayer player, BlockPos gatewayPos) {
		ServerLevel from = player.level();
		if (from.dimension() == ModDimensions.SKY_REALM) {
			goHome(player);
		} else {
			player.setAttached(ModAttachments.REALM_RETURN_POS, GlobalPos.of(from.dimension(), gatewayPos.above()));
			goToRealm(player);
		}
	}

	public static void goToRealm(ServerPlayer player) {
		ServerLevel realm = player.level().getServer().getLevel(ModDimensions.SKY_REALM);
		if (realm == null) {
			return;
		}
		BlockPos arrival = ensureArrivalPlaza(realm);
		player.teleport(new TeleportTransition(realm, Vec3.atBottomCenterOf(arrival), Vec3.ZERO, 180f, 0f,
			TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET)));
	}

	public static void goHome(ServerPlayer player) {
		GlobalPos ret = player.getAttached(ModAttachments.REALM_RETURN_POS);
		ServerLevel target = ret == null ? null : player.level().getServer().getLevel(ret.dimension());
		if (target == null) {
			player.teleport(TeleportTransition.createDefault(player, TeleportTransition.PLAY_PORTAL_SOUND));
			return;
		}
		BlockPos pos = ret.pos();
		target.getChunk(pos);
		// If the return spot was built over, climb up to the first free space.
		while (pos.getY() < target.getMaxY() && (!target.getBlockState(pos).isAir() || !target.getBlockState(pos.above()).isAir())) {
			pos = pos.above();
		}
		player.teleport(new TeleportTransition(target, Vec3.atBottomCenterOf(pos), Vec3.ZERO, player.getYRot(), 0f,
			TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET)));
	}

	/**
	 * Builds (once) a small sunstone plaza with a return gateway at the arrival point and returns the
	 * position the player should stand on.
	 */
	public static BlockPos ensureArrivalPlaza(ServerLevel realm) {
		int x = ARRIVAL_COLUMN.getX(), z = ARRIVAL_COLUMN.getZ();
		realm.getChunk(x >> 4, z >> 4);
		int top = realm.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
		if (top <= realm.getMinY() + 1) {
			top = 120; // safety net: should never happen, the central island always exists
		}
		BlockPos floor = new BlockPos(x, top - 1, z);
		BlockPos gateway = floor.offset(0, 1, -3);
		if (!realm.getBlockState(gateway).is(ModBlocks.SKY_GATEWAY)) {
			for (int dx = -3; dx <= 3; dx++) {
				for (int dz = -5; dz <= 3; dz++) {
					boolean edge = Math.abs(dx) == 3 || dz == -5 || dz == 3;
					BlockPos p = floor.offset(dx, 0, dz);
					realm.setBlockAndUpdate(p, edge ? ModBlocks.CHISELED_SUNSTONE.defaultBlockState() : ModBlocks.SUNSTONE_BRICKS.defaultBlockState());
					for (int dy = 1; dy <= 4; dy++) {
						BlockPos air = p.above(dy);
						if (!realm.getBlockState(air).is(ModBlocks.SKY_GATEWAY)) {
							realm.setBlockAndUpdate(air, Blocks.AIR.defaultBlockState());
						}
					}
				}
			}
			realm.setBlockAndUpdate(gateway, ModBlocks.SKY_GATEWAY.defaultBlockState());
			realm.setBlockAndUpdate(floor.offset(-3, 1, 3), ModBlocks.ARCANE_LAMP.defaultBlockState());
			realm.setBlockAndUpdate(floor.offset(3, 1, 3), ModBlocks.ARCANE_LAMP.defaultBlockState());
			realm.playSound(null, gateway, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1f, 1f);
		}
		return floor.above();
	}

	public static boolean isRealm(Level level) {
		return level.dimension() == ModDimensions.SKY_REALM;
	}
}
