package com.family.fantasydimensions.boss;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.LivingEntity;

/**
 * Boss bar and phase tracking shared by every boss. Phase 1 above 60% health, phase 2 down to 30%,
 * phase 3 (enraged) below that. Each phase change is announced to nearby players.
 */
public final class BossBar {
	private final LivingEntity boss;
	private final ServerBossEvent event;
	private int phase = 1;

	public BossBar(LivingEntity boss, BossEvent.BossBarColor color) {
		this.boss = boss;
		this.event = new ServerBossEvent(Mth.createInsecureUUID(boss.getRandom()), boss.getDisplayName(), color,
			BossEvent.BossBarOverlay.NOTCHED_10);
		event.setPlayBossMusic(true);
	}

	public int phase() {
		return phase;
	}

	public int viewers() {
		return event.getPlayers().size();
	}

	/** Updates the bar; returns the new phase if it just changed, else 0. */
	public int tick() {
		event.setProgress(boss.getHealth() / boss.getMaxHealth());
		float f = boss.getHealth() / boss.getMaxHealth();
		int now = f > 0.6F ? 1 : f > 0.3F ? 2 : 3;
		if (now > phase) {
			phase = now;
			for (ServerPlayer p : event.getPlayers()) {
				p.sendSystemMessage(Component.translatable("boss.fantasydimensions.phase" + now, boss.getDisplayName()));
			}
			if (now == 3) {
				event.setDarkenScreen(true);
			}
			boss.playSound(com.family.fantasydimensions.registry.ModSounds.BOSS_PHASE, 4F, 1F);
			return now;
		}
		return 0;
	}

	public void setName(Component name) {
		event.setName(name);
	}

	public void add(ServerPlayer p) {
		event.addPlayer(p);
	}

	public void remove(ServerPlayer p) {
		event.removePlayer(p);
	}

	public void finish() {
		event.setProgress(0F);
		event.removeAllPlayers();
	}
}
