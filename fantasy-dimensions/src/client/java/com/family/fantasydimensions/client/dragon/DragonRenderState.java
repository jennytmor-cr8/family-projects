package com.family.fantasydimensions.client.dragon;

import com.family.fantasydimensions.dragon.DragonElement;
import com.family.fantasydimensions.dragon.DragonStage;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.jspecify.annotations.Nullable;

public class DragonRenderState extends LivingEntityRenderState {
	public DragonElement element = DragonElement.FIRE;
	public DragonStage stage = DragonStage.HATCHLING;
	public boolean flying;
	public boolean breathing;
	public boolean sitting;
	public boolean saddled;
	public boolean ridden;
	public @Nullable String armor;
	public float verticalSpeed;
	public float turnRate;
	public boolean boss;
	public float attackAnim;
}
