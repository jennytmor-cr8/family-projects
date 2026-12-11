package com.family.fantasydimensions.dragon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * The inherited, individual stats of a dragon. Each value is a multiplier around 1.0.
 * Eggs carry genes; hatchlings keep them for life, and breeding mixes the parents' genes.
 */
public record DragonGenes(DragonElement element, float vitality, float strength, float agility, float power) {
	public static final float MIN = 0.75F;
	public static final float MAX = 1.5F;

	public static final Codec<DragonGenes> CODEC = RecordCodecBuilder.create(i -> i.group(
		DragonElement.CODEC.fieldOf("element").forGetter(DragonGenes::element),
		Codec.FLOAT.fieldOf("vitality").forGetter(DragonGenes::vitality),
		Codec.FLOAT.fieldOf("strength").forGetter(DragonGenes::strength),
		Codec.FLOAT.fieldOf("agility").forGetter(DragonGenes::agility),
		Codec.FLOAT.fieldOf("power").forGetter(DragonGenes::power)
	).apply(i, DragonGenes::new));

	public static final StreamCodec<ByteBuf, DragonGenes> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.idMapper(i -> DragonElement.values()[i], DragonElement::ordinal), DragonGenes::element,
		ByteBufCodecs.FLOAT, DragonGenes::vitality,
		ByteBufCodecs.FLOAT, DragonGenes::strength,
		ByteBufCodecs.FLOAT, DragonGenes::agility,
		ByteBufCodecs.FLOAT, DragonGenes::power,
		DragonGenes::new);

	public static DragonGenes random(DragonElement element, RandomSource random) {
		return new DragonGenes(element, roll(random), roll(random), roll(random), roll(random));
	}

	private static float roll(RandomSource random) {
		return Mth.clamp(0.9F + random.nextFloat() * 0.25F, MIN, MAX);
	}

	/** Offspring: average of the parents plus a small mutation, so careful breeding slowly improves dragons. */
	public static DragonGenes breed(DragonGenes a, DragonGenes b, RandomSource random) {
		DragonElement element = random.nextBoolean() ? a.element : b.element;
		return new DragonGenes(element, mix(a.vitality, b.vitality, random), mix(a.strength, b.strength, random),
			mix(a.agility, b.agility, random), mix(a.power, b.power, random));
	}

	private static float mix(float x, float y, RandomSource random) {
		float avg = (x + y) / 2F;
		float mutation = (random.nextFloat() - 0.35F) * 0.12F;
		return Mth.clamp(avg + mutation, MIN, MAX);
	}

	/** Genes after an Arcane Infuser empowers the egg: every trait a little stronger. */
	public DragonGenes empowered() {
		return new DragonGenes(element, Mth.clamp(vitality + 0.06F, MIN, MAX), Mth.clamp(strength + 0.06F, MIN, MAX),
			Mth.clamp(agility + 0.06F, MIN, MAX), Mth.clamp(power + 0.06F, MIN, MAX));
	}

	/** 1-5 stars summarising the genes, shown on eggs and in the dragon screen. */
	public int stars() {
		float total = (vitality + strength + agility + power) / 4F;
		return Mth.clamp(Math.round((total - 0.85F) / 0.1F) + 1, 1, 5);
	}
}
