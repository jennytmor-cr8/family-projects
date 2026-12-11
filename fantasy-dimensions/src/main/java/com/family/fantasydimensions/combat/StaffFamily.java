package com.family.fantasydimensions.combat;

/** The eight staff designs, each with its own kind of spell. */
public enum StaffFamily {
	/** Lantern staffs: homing spell orbs. */
	LANTERN("Lantern Staff", 24, "Fires homing spell orbs"),
	/** Phial staffs: support magic for you and your friends. */
	PHIAL("Phial Staff", 200, "Blesses you and nearby friends"),
	/** Tidehook staffs: a heavy piercing blast that splashes. */
	TIDEHOOK("Tidehook Staff", 40, "Launches an exploding spell blast"),
	/** Snowflake staffs: a fan of shards. */
	SNOWFLAKE("Snowflake Staff", 30, "Shoots a volley of five shards"),
	/** Orbit staffs: summon spirits. */
	ORBIT("Orbit Staff", 300, "Summons spirits that fight for you"),
	/** Wingstone staffs: teleportation. */
	WINGSTONE("Wingstone Staff", 60, "Teleports you where you look"),
	/** Runeframe staffs: chain lightning style magic. */
	RUNEFRAME("Runeframe Staff", 50, "Casts a spell that chains between enemies"),
	/** Gemwood staffs: simple starter bolts. */
	GEMWOOD("Gemwood Staff", 14, "Fires a magic bolt");

	private final String name;
	private final int cooldown;
	private final String description;

	StaffFamily(String name, int cooldown, String description) {
		this.name = name;
		this.cooldown = cooldown;
		this.description = description;
	}

	public String displayName() {
		return name;
	}

	public int cooldown() {
		return cooldown;
	}

	public String description() {
		return description;
	}

	public String id() {
		return name().toLowerCase();
	}
}
