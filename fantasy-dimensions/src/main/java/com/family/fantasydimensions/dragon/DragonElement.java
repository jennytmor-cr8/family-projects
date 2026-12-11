package com.family.fantasydimensions.dragon;

import com.mojang.serialization.Codec;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.StringRepresentable;

/** The four elements a tameable dragon can belong to. */
public enum DragonElement implements StringRepresentable {
	FIRE("fire", "Fire", 0xFF6A1E),
	ICE("ice", "Ice", 0x9AF0FF),
	LIGHTNING("lightning", "Lightning", 0xFFE14A),
	WATER("water", "Water", 0x3CE0D0);

	public static final Codec<DragonElement> CODEC = StringRepresentable.fromEnum(DragonElement::values);

	private final String id;
	private final String displayName;
	private final int color;

	DragonElement(String id, String displayName, int color) {
		this.id = id;
		this.displayName = displayName;
		this.color = color;
	}

	public String id() {
		return id;
	}

	public String displayName() {
		return displayName;
	}

	/** Particle used for this element's breath and abilities. */
	public ParticleOptions particle() {
		return switch (this) {
			case FIRE -> ParticleTypes.FLAME;
			case ICE -> ParticleTypes.SNOWFLAKE;
			case LIGHTNING -> ParticleTypes.ELECTRIC_SPARK;
			case WATER -> ParticleTypes.SPLASH;
		};
	}

	public int color() {
		return color;
	}

	@Override
	public String getSerializedName() {
		return id;
	}

	public static DragonElement byId(String id) {
		for (DragonElement e : values()) {
			if (e.id.equals(id)) {
				return e;
			}
		}
		return FIRE;
	}
}
