package com.family.fantasydimensions.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Picks a biome for every position from the same {@link SkyRealmLayout} the terrain uses.
 * Besides one biome per region there are two special biomes: the crystal caverns inside the
 * Crystal Isles and the Hidden Isles high above everything.
 */
public class SkyRealmBiomeSource extends BiomeSource {
	public static final MapCodec<SkyRealmBiomeSource> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
		Codec.unboundedMap(Codec.STRING, Biome.CODEC).fieldOf("regions").forGetter(s -> s.byName),
		Biome.CODEC.fieldOf("crystal_caverns").forGetter(s -> s.crystalCaverns),
		Biome.CODEC.fieldOf("hidden_isles").forGetter(s -> s.hiddenIsles)
	).apply(i, i.stable(SkyRealmBiomeSource::new)));

	private final Map<String, Holder<Biome>> byName;
	private final Map<SkyRegion, Holder<Biome>> byRegion = new EnumMap<>(SkyRegion.class);
	private final Holder<Biome> crystalCaverns;
	private final Holder<Biome> hiddenIsles;
	private volatile SkyRealmLayout layout = new SkyRealmLayout(0);

	public SkyRealmBiomeSource(Map<String, Holder<Biome>> byName, Holder<Biome> crystalCaverns, Holder<Biome> hiddenIsles) {
		this.byName = byName;
		this.crystalCaverns = crystalCaverns;
		this.hiddenIsles = hiddenIsles;
		for (SkyRegion region : SkyRegion.values()) {
			Holder<Biome> biome = byName.get(region.id);
			if (biome == null) {
				throw new IllegalArgumentException("Sky Realm biome source is missing region " + region.id);
			}
			byRegion.put(region, biome);
		}
	}

	void setLayout(SkyRealmLayout layout) {
		this.layout = layout;
	}

	@Override
	protected MapCodec<? extends BiomeSource> codec() {
		return CODEC;
	}

	@Override
	protected Stream<Holder<Biome>> collectPossibleBiomes() {
		return Stream.concat(byRegion.values().stream(), Stream.of(crystalCaverns, hiddenIsles)).distinct();
	}

	@Override
	public Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ, Climate.Sampler sampler) {
		int x = QuartPos.toBlock(quartX) + 2;
		int y = QuartPos.toBlock(quartY) + 2;
		int z = QuartPos.toBlock(quartZ) + 2;
		SkyRealmLayout l = this.layout;
		if (y >= SkyRealmLayout.HIDDEN_MIN_Y && l.isHiddenIsland(x, y, z)) {
			return hiddenIsles;
		}
		SkyRegion region = l.regionAt(x, z);
		if (region == SkyRegion.CRYSTAL_ISLES && y < 140 && l.isCrystalCavern(x, y, z)) {
			return crystalCaverns;
		}
		return byRegion.get(region);
	}
}
