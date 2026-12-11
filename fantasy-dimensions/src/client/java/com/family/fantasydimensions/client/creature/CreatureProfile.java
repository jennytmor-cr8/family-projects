package com.family.fantasydimensions.client.creature;

/**
 * How one creature moves. Values drive the shared {@link CreatureModel} so every mob keeps its own rhythm.
 *
 * @param flapSpeed   wing beats per tick (radians)
 * @param flapAmp     wing beat amplitude
 * @param hover       true when the body bobs in the air instead of walking
 * @param stride      leg swing amplitude
 * @param tailSway    tail sway amplitude
 * @param translucent use alpha blending for ghostly creatures
 */
public record CreatureProfile(float flapSpeed, float flapAmp, boolean hover, float stride, float tailSway, boolean translucent) {
	public static final CreatureProfile LUMIFAWN = new CreatureProfile(0, 0, false, 1.0F, 0.25F, false);
	public static final CreatureProfile SKY_RAY = new CreatureProfile(0.12F, 0.45F, true, 0, 0.3F, false);
	public static final CreatureProfile GLIMMER_MOTH = new CreatureProfile(1.1F, 0.9F, true, 0, 0, false);
	public static final CreatureProfile GOLEM = new CreatureProfile(0, 0, false, 0.7F, 0, false);
	public static final CreatureProfile EMBER_IMP = new CreatureProfile(0.7F, 0.5F, false, 1.1F, 0.4F, false);
	public static final CreatureProfile SHADE_WRAITH = new CreatureProfile(0, 0, true, 0, 0.35F, true);
	public static final CreatureProfile FROST_WOLF = new CreatureProfile(0, 0, false, 1.2F, 0.35F, false);
	public static final CreatureProfile SENTINEL = new CreatureProfile(0, 0, false, 0.6F, 0, false);
	public static final CreatureProfile COLOSSUS = new CreatureProfile(0, 0, false, 0.5F, 0, false);
	public static final CreatureProfile ARCHMAGE = new CreatureProfile(0, 0, true, 0, 0.2F, false);
}
