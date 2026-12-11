package com.family.fantasydimensions.client.mixin;

import com.family.fantasydimensions.registry.ModSounds;
import com.family.fantasydimensions.world.ModDimensions;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.Music;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Plays "Wings of the Ancients" while a Sky Realm boss fight is on screen (vanilla only does this in the End). */
@Mixin(Minecraft.class)
public abstract class BossMusicMixin {
	private static final Music FANTASYDIMENSIONS$BOSS = new Music(ModSounds.MUSIC_BOSS, 0, 0, true);

	@Inject(method = "getSituationalMusic", at = @At("HEAD"), cancellable = true)
	private void fantasydimensions$bossMusic(CallbackInfoReturnable<Music> cir) {
		Minecraft mc = (Minecraft) (Object) this;
		if (mc.player != null && mc.gui.screen() == null && mc.player.level().dimension() == ModDimensions.SKY_REALM
				&& mc.gui.hud.getBossOverlay().shouldPlayMusic()) {
			cir.setReturnValue(FANTASYDIMENSIONS$BOSS);
		}
	}
}
