package com.family.fantasydimensions.registry;

import com.family.fantasydimensions.FantasyDimensions;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/** Original Fantasy Dimensions sounds (synthesized by tools/gen_sounds.py and tools/gen_music.py). */
public final class ModSounds {
	private ModSounds() {}

	public static final SoundEvent DRAGON_AMBIENT = register("dragon.ambient");
	public static final SoundEvent DRAGON_HATCHLING = register("dragon.hatchling");
	public static final SoundEvent DRAGON_HURT = register("dragon.hurt");
	public static final SoundEvent DRAGON_DEATH = register("dragon.death");
	public static final SoundEvent DRAGON_ROAR = register("dragon.roar");
	public static final SoundEvent DRAGON_BREATH_FIRE = register("dragon.breath.fire");
	public static final SoundEvent DRAGON_BREATH_ICE = register("dragon.breath.ice");
	public static final SoundEvent DRAGON_BREATH_LIGHTNING = register("dragon.breath.lightning");
	public static final SoundEvent DRAGON_BREATH_WATER = register("dragon.breath.water");
	public static final SoundEvent DRAGON_FLAP = register("dragon.flap");
	public static final SoundEvent LUMIFAWN_AMBIENT = register("lumifawn.ambient");
	public static final SoundEvent LUMIFAWN_HURT = register("lumifawn.hurt");
	public static final SoundEvent LUMIFAWN_DEATH = register("lumifawn.death");
	public static final SoundEvent SKY_RAY_AMBIENT = register("sky_ray.ambient");
	public static final SoundEvent GLIMMER_MOTH_AMBIENT = register("glimmer_moth.ambient");
	public static final SoundEvent CRYSTAL_GOLEM_AMBIENT = register("crystal_golem.ambient");
	public static final SoundEvent CRYSTAL_GOLEM_HURT = register("crystal_golem.hurt");
	public static final SoundEvent CRYSTAL_GOLEM_DEATH = register("crystal_golem.death");
	public static final SoundEvent EMBER_IMP_AMBIENT = register("ember_imp.ambient");
	public static final SoundEvent EMBER_IMP_HURT = register("ember_imp.hurt");
	public static final SoundEvent EMBER_IMP_DEATH = register("ember_imp.death");
	public static final SoundEvent EMBER_IMP_SHOOT = register("ember_imp.shoot");
	public static final SoundEvent SHADE_WRAITH_AMBIENT = register("shade_wraith.ambient");
	public static final SoundEvent SHADE_WRAITH_HURT = register("shade_wraith.hurt");
	public static final SoundEvent SHADE_WRAITH_DEATH = register("shade_wraith.death");
	public static final SoundEvent FROST_WOLF_AMBIENT = register("frost_wolf.ambient");
	public static final SoundEvent FROST_WOLF_HURT = register("frost_wolf.hurt");
	public static final SoundEvent FROST_WOLF_DEATH = register("frost_wolf.death");
	public static final SoundEvent RUIN_SENTINEL_AMBIENT = register("ruin_sentinel.ambient");
	public static final SoundEvent RUIN_SENTINEL_HURT = register("ruin_sentinel.hurt");
	public static final SoundEvent RUIN_SENTINEL_DEATH = register("ruin_sentinel.death");
	public static final SoundEvent RUIN_SENTINEL_SLAM = register("ruin_sentinel.slam");
	public static final SoundEvent CRYSTAL_COLOSSUS_AMBIENT = register("crystal_colossus.ambient");
	public static final SoundEvent CRYSTAL_COLOSSUS_ROAR = register("crystal_colossus.roar");
	public static final SoundEvent CRYSTAL_COLOSSUS_HURT = register("crystal_colossus.hurt");
	public static final SoundEvent CRYSTAL_COLOSSUS_DEATH = register("crystal_colossus.death");
	public static final SoundEvent CRYSTAL_COLOSSUS_SLAM = register("crystal_colossus.slam");
	public static final SoundEvent ARCHMAGE_AMBIENT = register("archmage.ambient");
	public static final SoundEvent ARCHMAGE_HURT = register("archmage.hurt");
	public static final SoundEvent ARCHMAGE_DEATH = register("archmage.death");
	public static final SoundEvent ARCHMAGE_CAST = register("archmage.cast");
	public static final SoundEvent MAGIC_TELEPORT = register("magic.teleport");
	public static final SoundEvent BOSS_PHASE = register("boss.phase");
	public static final SoundEvent ANCIENT_DRAGON_ROAR = register("ancient_dragon.roar");
	public static final SoundEvent ANCIENT_DRAGON_STORM = register("ancient_dragon.storm");
	public static final SoundEvent STAFF_CAST = register("staff.cast");
	public static final SoundEvent STAFF_SUMMON = register("staff.summon");
	public static final SoundEvent STAFF_SHIELD = register("staff.shield");
	public static final SoundEvent SPELL_IMPACT = register("spell.impact");
	public static final SoundEvent ALTAR_SUMMON = register("altar.summon");
	public static final SoundEvent GATEWAY_TRAVEL = register("gateway.travel");
	public static final SoundEvent INFUSER_FINISH = register("infuser.finish");
	public static final SoundEvent DRAGON_EGG_CRACK = register("dragon_egg.crack");
	public static final Holder.Reference<SoundEvent> MUSIC_REALM_CALM = registerHolder("music.realm_calm");
	public static final Holder.Reference<SoundEvent> MUSIC_REALM_CRYSTAL = registerHolder("music.realm_crystal");
	public static final Holder.Reference<SoundEvent> MUSIC_REALM_DARK = registerHolder("music.realm_dark");
	public static final Holder.Reference<SoundEvent> MUSIC_BOSS = registerHolder("music.boss");

	private static SoundEvent register(String name) {
		Identifier id = FantasyDimensions.id(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	private static Holder.Reference<SoundEvent> registerHolder(String name) {
		Identifier id = FantasyDimensions.id(name);
		return Registry.registerForHolder(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	public static void init() {}
}
