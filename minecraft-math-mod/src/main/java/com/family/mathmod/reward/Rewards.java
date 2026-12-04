package com.family.mathmod.reward;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Prize tables. Pure Java (item ids are strings) so it can be tested without Minecraft.
 * The better the streak of correct answers, the better the tier.
 * Each roll offers three prizes from three different categories.
 */
public final class Rewards {
    private Rewards() {}

    public enum Category { FOOD, TOOLS, MATERIALS, SPECIAL }

    private static Reward r(String id, int n) {
        return new Reward("minecraft:" + id, n);
    }

    /** TABLE[category][tier]. Tier 0 = streak 1-2, 1 = 3-5, 2 = 6-9, 3 = 10+. */
    private static final List<List<List<Reward>>> TABLE = List.of(
            // FOOD & health
            List.of(
                    List.of(r("bread", 6), r("cooked_porkchop", 5), r("apple", 4), r("baked_potato", 6), r("cooked_chicken", 5)),
                    List.of(r("cooked_beef", 12), r("golden_carrot", 8), r("golden_apple", 1), r("pumpkin_pie", 6)),
                    List.of(r("golden_apple", 2), r("golden_carrot", 16), r("cooked_beef", 24)),
                    List.of(r("golden_apple", 4), r("enchanted_golden_apple", 1), r("golden_carrot", 32))),
            // TOOLS & gear
            List.of(
                    List.of(r("stone_pickaxe", 1), r("stone_sword", 1), r("stone_axe", 1), r("shield", 1), r("arrow", 16), r("torch", 24)),
                    List.of(r("iron_pickaxe", 1), r("iron_sword", 1), r("iron_axe", 1), r("crossbow", 1), r("iron_helmet", 1), r("iron_boots", 1)),
                    List.of(r("iron_chestplate", 1), r("iron_leggings", 1), r("diamond_axe", 1), r("diamond_shovel", 1)),
                    List.of(r("diamond_pickaxe", 1), r("diamond_sword", 1), r("diamond_chestplate", 1), r("diamond_helmet", 1))),
            // rare MATERIALS
            List.of(
                    List.of(r("iron_ingot", 6), r("coal", 16), r("redstone", 16), r("lapis_lazuli", 8), r("copper_ingot", 16)),
                    List.of(r("gold_ingot", 8), r("iron_ingot", 16), r("emerald", 3), r("diamond", 1)),
                    List.of(r("diamond", 3), r("emerald", 8), r("gold_ingot", 16), r("obsidian", 4)),
                    List.of(r("diamond", 6), r("netherite_ingot", 1), r("emerald", 16))),
            // SPECIAL items
            List.of(
                    List.of(r("experience_bottle", 4), r("name_tag", 1), r("compass", 1), r("lead", 2), r("clock", 1)),
                    List.of(r("ender_pearl", 3), r("experience_bottle", 12), r("saddle", 1), r("enchanting_table", 1)),
                    List.of(r("ender_pearl", 6), r("experience_bottle", 24), r("anvil", 1), r("brewing_stand", 1)),
                    List.of(r("totem_of_undying", 1), r("experience_bottle", 64), r("ender_pearl", 16), r("ender_chest", 1))));

    public static int tierFor(int streak) {
        if (streak >= 10) return 3;
        if (streak >= 6) return 2;
        if (streak >= 3) return 1;
        return 0;
    }

    /** Three prizes from three different categories, quality depending on the streak. */
    public static List<Reward> roll(Random rnd, int streak) {
        int tier = tierFor(streak);
        List<Integer> cats = new ArrayList<>(List.of(0, 1, 2, 3));
        Collections.shuffle(cats, rnd);
        List<Reward> out = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            List<Reward> pool = TABLE.get(cats.get(i)).get(tier);
            out.add(pool.get(rnd.nextInt(pool.size())));
        }
        return out;
    }

    /** For tests: every reward in every tier. */
    public static List<Reward> all() {
        List<Reward> out = new ArrayList<>();
        for (List<List<Reward>> cat : TABLE) for (List<Reward> tier : cat) out.addAll(tier);
        return out;
    }
}
