package com.family.mathmod.client;

import com.family.mathmod.question.Topic;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Pick any number of topics. Opens on first join and with the K key. */
class TopicScreen extends Screen {
    private final Set<String> chosen = new LinkedHashSet<>(ClientTopics.get());
    private final List<Button> toggles = new ArrayList<>();
    private Button done;

    TopicScreen() {
        super(Component.literal("על מה תרצו לתרגל?"));
    }

    @Override
    protected void init() {
        toggles.clear();
        int cx = width / 2;
        int y = height / 2 - 55;
        for (Topic t : Topic.values()) {
            Button b = Button.builder(label(t), btn -> {
                if (!chosen.remove(t.id)) chosen.add(t.id);
                refresh();
            }).bounds(cx - 100, y, 200, 20).build();
            toggles.add(b);
            addRenderableWidget(b);
            y += 26;
        }
        done = Button.builder(Component.literal("אישור"), btn -> {
            ClientTopics.save(chosen);
            MathModClient.sendTopics();
            onClose();
        }).bounds(cx - 60, y + 10, 120, 20).build();
        addRenderableWidget(done);
        refresh();
    }

    private Component label(Topic t) {
        return Component.literal((chosen.contains(t.id) ? "[V]  " : "[  ]  ") + t.label);
    }

    private void refresh() {
        Topic[] all = Topic.values();
        for (int i = 0; i < all.length; i++) toggles.get(i).setMessage(label(all[i]));
        done.active = !chosen.isEmpty();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        context.centeredText(font, title, width / 2, height / 2 - 85, 0xFFFFFFFF);
        context.centeredText(font, Component.literal("אפשר לבחור כמה נושאים שרוצים"),
                width / 2, height / 2 - 72, 0xFFAAAAAA);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
