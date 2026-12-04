package com.family.mathmod.reward;

/** An item the player may choose as a prize. {@code itemId} is a registry id like "minecraft:diamond". */
public record Reward(String itemId, int count) {}
