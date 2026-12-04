package com.family.mathmod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Settings file: {@code config/mathmod.json} (created with defaults on first start). */
public class MathConfig {
    /** A question appears every random time between these two values, in minutes. */
    public double minMinutes = 3.0;
    public double maxMinutes = 5.0;
    /** Highest school grade (1-6) the questions may come from. */
    public int maxGrade = 6;
    /** Cannot take damage while a question or reward screen is open. */
    public boolean invulnerableWhileOpen = true;
    /** After a wrong answer, show the right one in the action bar. */
    public boolean showCorrectAnswerOnMistake = false;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static MathConfig load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("mathmod.json");
        MathConfig cfg = new MathConfig();
        try {
            if (Files.exists(file)) {
                MathConfig read = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), MathConfig.class);
                if (read != null) cfg = read;
            }
            Files.writeString(file, GSON.toJson(cfg), StandardCharsets.UTF_8); // rewrite so new options appear
        } catch (IOException | RuntimeException e) {
            System.err.println("[mathmod] could not read config, using defaults: " + e);
        }
        cfg.minMinutes = Math.max(0.1, cfg.minMinutes);
        cfg.maxMinutes = Math.max(cfg.minMinutes, cfg.maxMinutes);
        cfg.maxGrade = Math.max(1, Math.min(6, cfg.maxGrade));
        return cfg;
    }
}
