package com.family.fantasydimensions.dragon;

/** Growth stages. Growth points come from time (1 per tick) and feeding. */
public enum DragonStage {
	HATCHLING("Hatchling", 0, 0.32F),
	JUVENILE("Juvenile", 24000, 0.55F),
	ADOLESCENT("Adolescent", 60000, 0.8F),
	ADULT("Adult", 108000, 1.15F);

	private final String displayName;
	private final int growthNeeded;
	private final float scale;

	DragonStage(String displayName, int growthNeeded, float scale) {
		this.displayName = displayName;
		this.growthNeeded = growthNeeded;
		this.scale = scale;
	}

	public String displayName() {
		return displayName;
	}

	public int growthNeeded() {
		return growthNeeded;
	}

	public float scale() {
		return scale;
	}

	public static DragonStage forGrowth(int growth) {
		DragonStage result = HATCHLING;
		for (DragonStage s : values()) {
			if (growth >= s.growthNeeded) {
				result = s;
			}
		}
		return result;
	}

	public DragonStage next() {
		return this == ADULT ? ADULT : values()[ordinal() + 1];
	}

	public boolean canBeRidden() {
		return ordinal() >= ADOLESCENT.ordinal();
	}

	public boolean canFly() {
		return this == ADULT;
	}
}
