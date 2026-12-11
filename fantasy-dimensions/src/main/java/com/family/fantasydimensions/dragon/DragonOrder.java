package com.family.fantasydimensions.dragon;

/** What a tamed dragon does when it is not being ridden. */
public enum DragonOrder {
	FOLLOW("Follow", "Follows you and fights whatever attacks you."),
	SIT("Stay", "Sits and waits."),
	GUARD("Guard", "Guards the spot it was ordered at and attacks hostile monsters nearby."),
	GATHER("Gather", "Collects dropped items nearby and delivers them to its linked chest."),
	WANDER("Roam", "Roams freely near where it was ordered.");

	private final String displayName;
	private final String description;

	DragonOrder(String displayName, String description) {
		this.displayName = displayName;
		this.description = description;
	}

	public String displayName() {
		return displayName;
	}

	public String description() {
		return description;
	}

	public static DragonOrder byOrdinal(int i) {
		DragonOrder[] v = values();
		return v[Math.floorMod(i, v.length)];
	}
}
