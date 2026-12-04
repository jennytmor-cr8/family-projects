package com.family.mathmod.client;

import com.family.mathmod.question.Topic;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** The topics this player picked, remembered in {@code config/mathmod-topics.json}. */
final class ClientTopics {
    private ClientTopics() {}

    private static final Gson GSON = new Gson();
    private static Set<String> selected = new LinkedHashSet<>();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("mathmod-topics.json");
    }

    static void load() {
        selected = new LinkedHashSet<>();
        try {
            if (Files.exists(file())) {
                List<String> ids = GSON.fromJson(Files.readString(file(), StandardCharsets.UTF_8),
                        new TypeToken<List<String>>() {}.getType());
                if (ids != null) for (String id : ids) if (Topic.byId(id) != null) selected.add(id);
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[mathmod] could not read topics: " + e);
        }
    }

    static void save(Set<String> ids) {
        selected = new LinkedHashSet<>(ids);
        try {
            Files.writeString(file(), GSON.toJson(new ArrayList<>(selected)), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("[mathmod] could not save topics: " + e);
        }
    }

    static Set<String> get() {
        return selected;
    }

    static boolean isEmpty() {
        return selected.isEmpty();
    }
}
