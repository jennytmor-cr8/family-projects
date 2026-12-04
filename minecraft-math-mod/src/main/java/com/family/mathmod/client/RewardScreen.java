package com.family.mathmod.client;

import com.family.mathmod.net.Payloads.ChoosePayload;
import com.family.mathmod.net.Payloads.RewardPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

/** Correct answer! Pick one of three prizes. Esc does not close this screen. */
class RewardScreen extends Screen {
    private final RewardPayload payload;
    private final List<ItemStack> stacks = new ArrayList<>();
    private boolean chosen = false;

    RewardScreen(RewardPayload payload) {
        super(Text.literal("תשובה נכונה!"));
        this.payload = payload;
        for (String e : payload.entries()) {
            String[] parts = e.split("\\|");
            var item = Registries.ITEM.get(Identifier.of(parts[0]));
            int count = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
            stacks.add(item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item, Math.min(count, item.getMaxCount())));
        }
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int y = height / 2 - 30;
        for (int i = 0; i < stacks.size(); i++) {
            ItemStack s = stacks.get(i);
            int idx = i;
            Text label = s.isEmpty() ? Text.literal("?")
                    : s.getName().copy().append(Text.literal("  x" + s.getCount()));
            addDrawableChild(ButtonWidget.builder(label, b -> choose(idx))
                    .dimensions(cx - 90, y, 200, 24).build());
            y += 30;
        }
    }

    private void choose(int index) {
        chosen = true;
        ClientPlayNetworking.send(new ChoosePayload(index));
        close();
    }

    @Override
    public void removed() {
        if (!chosen) {
            chosen = true;
            ClientPlayNetworking.send(new ChoosePayload(-1)); // disconnect / forced close
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int cx = width / 2;
        context.drawCenteredTextWithShadow(textRenderer, title, cx, height / 2 - 70, 0x55FF55);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("רצף תשובות נכונות: " + payload.streak()),
                cx, height / 2 - 56, 0xFFD27F);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("בחרו פרס אחד"), cx, height / 2 - 43, 0xFFFFFF);
        int y = height / 2 - 30;
        for (ItemStack s : stacks) {
            if (!s.isEmpty()) context.drawItem(s, cx - 90 - 22, y + 4); // icon left of its button
            y += 30;
        }
    }
}
