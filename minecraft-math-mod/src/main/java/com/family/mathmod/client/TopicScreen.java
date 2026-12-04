package com.family.mathmod.client;

import com.family.mathmod.question.Topic;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Pick any number of topics. Opens on first join and with the K key. */
class TopicScreen extends Screen {
    private final Set<String> chosen = new LinkedHashSet<>(ClientTopics.get());
    private final List<ButtonWidget> toggles = new ArrayList<>();
    private ButtonWidget done;

    TopicScreen() {
        super(Text.literal("על מה תרצו לתרגל?"));
    }

    @Override
    protected void init() {
        toggles.clear();
        int cx = width / 2;
        int y = height / 2 - 55;
        for (Topic t : Topic.values()) {
            ButtonWidget b = ButtonWidget.builder(label(t), btn -> {
                if (!chosen.remove(t.id)) chosen.add(t.id);
                refresh();
            }).dimensions(cx - 100, y, 200, 20).build();
            toggles.add(b);
            addDrawableChild(b);
            y += 26;
        }
        done = ButtonWidget.builder(Text.literal("אישור"), btn -> {
            ClientTopics.save(chosen);
            MathModClient.sendTopics();
            close();
        }).dimensions(cx - 60, y + 10, 120, 20).build();
        addDrawableChild(done);
        refresh();
    }

    private Text label(Topic t) {
        return Text.literal((chosen.contains(t.id) ? "[V]  " : "[  ]  ") + t.label);
    }

    private void refresh() {
        Topic[] all = Topic.values();
        for (int i = 0; i < all.length; i++) toggles.get(i).setMessage(label(all[i]));
        done.active = !chosen.isEmpty();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 85, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("אפשר לבחור כמה נושאים שרוצים"),
                width / 2, height / 2 - 72, 0xAAAAAA);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
