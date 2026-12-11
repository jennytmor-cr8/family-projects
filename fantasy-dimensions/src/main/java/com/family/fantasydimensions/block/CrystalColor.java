package com.family.fantasydimensions.block;

import net.minecraft.world.level.material.MapColor;

/** The eight glimmer crystal colors seen in the crystal caves (reference image 6). */
public enum CrystalColor {
	RED("red", "Red", MapColor.COLOR_RED, 0xFF3B4E),
	ORANGE("orange", "Orange", MapColor.COLOR_ORANGE, 0xFF9A2E),
	YELLOW("yellow", "Yellow", MapColor.COLOR_YELLOW, 0xFFE83B),
	LIME("lime", "Lime", MapColor.COLOR_LIGHT_GREEN, 0x7CFF3A),
	CYAN("cyan", "Cyan", MapColor.DIAMOND, 0x3BFFE0),
	BLUE("blue", "Blue", MapColor.COLOR_BLUE, 0x3B6BFF),
	PURPLE("purple", "Purple", MapColor.COLOR_PURPLE, 0xA63BFF),
	PINK("pink", "Pink", MapColor.COLOR_PINK, 0xFF3BC8);

	private final String id;
	private final String displayName;
	private final MapColor mapColor;
	private final int rgb;

	CrystalColor(String id, String displayName, MapColor mapColor, int rgb) {
		this.id = id;
		this.displayName = displayName;
		this.mapColor = mapColor;
		this.rgb = rgb;
	}

	public String id() { return id; }
	public String displayName() { return displayName; }
	public MapColor mapColor() { return mapColor; }
	public int rgb() { return rgb; }
}
