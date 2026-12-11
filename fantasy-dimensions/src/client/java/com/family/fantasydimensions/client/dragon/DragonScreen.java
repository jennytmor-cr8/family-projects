package com.family.fantasydimensions.client.dragon;

import com.family.fantasydimensions.FantasyDimensions;
import com.family.fantasydimensions.dragon.DragonEntity;
import com.family.fantasydimensions.dragon.DragonGenes;
import com.family.fantasydimensions.dragon.DragonMenu;
import com.family.fantasydimensions.dragon.DragonOrder;
import com.family.fantasydimensions.dragon.DragonStage;
import com.family.fantasydimensions.dragon.ModDragons;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;

/** Dragon management + equipment screen. */
public class DragonScreen extends AbstractContainerScreen<DragonMenu> {
	private static final Identifier BACKGROUND = FantasyDimensions.id("textures/gui/dragon.png");
	private final List<Button> orderButtons = new ArrayList<>();
	private EditBox nameBox;
	private Button abilityButton;
	private float xMouse;
	private float yMouse;

	public DragonScreen(DragonMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 248, 240);
		this.inventoryLabelX = 44;
		this.inventoryLabelY = 147;
	}

	@Override
	protected void init() {
		super.init();
		orderButtons.clear();
		DragonOrder[] orders = DragonOrder.values();
		for (int i = 0; i < orders.length; i++) {
			DragonOrder order = orders[i];
			Button b = Button.builder(Component.translatable("dragon_order.fantasydimensions." + order.name().toLowerCase()),
					btn -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, DragonMenu.BUTTON_ORDER_BASE + order.ordinal()))
				.bounds(leftPos + 8 + i * 47, topPos + 93, 45, 16)
				.tooltip(Tooltip.create(Component.translatable("dragon_order.fantasydimensions." + order.name().toLowerCase() + ".desc")))
				.build();
			orderButtons.add(addRenderableWidget(b));
		}
		abilityButton = addRenderableWidget(Button.builder(Component.translatable("screen.fantasydimensions.ability"),
				btn -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, DragonMenu.BUTTON_ABILITY))
			.bounds(leftPos + 96, topPos + 56, 28, 16)
			.tooltip(Tooltip.create(Component.translatable("screen.fantasydimensions.ability.desc", DragonEntity.ABILITY_LEVEL)))
			.build());
		nameBox = new EditBox(font, leftPos + 129, topPos + 76, 106, 12, Component.translatable("screen.fantasydimensions.name"));
		nameBox.setMaxLength(32);
		DragonEntity dragon = menu.dragon();
		if (dragon != null && dragon.hasCustomName()) {
			nameBox.setValue(dragon.getCustomName().getString());
		}
		nameBox.setHint(Component.translatable("screen.fantasydimensions.name_hint"));
		addRenderableWidget(nameBox);
	}

	@Override
	public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
		if (nameBox.isFocused()) {
			if (event.key() == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER) {
				sendName();
				nameBox.setFocused(false);
				return true;
			}
			if (event.key() != org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
				return nameBox.keyPressed(event) || nameBox.canConsumeInput() || super.keyPressed(event);
			}
		}
		return super.keyPressed(event);
	}

	private void sendName() {
		DragonEntity dragon = menu.dragon();
		if (dragon != null) {
			ClientPlayNetworking.send(new ModDragons.RenameDragonPayload(dragon.getId(), nameBox.getValue()));
		}
	}

	@Override
	public void removed() {
		DragonEntity dragon = menu.dragon();
		if (dragon != null) {
			String current = dragon.hasCustomName() ? dragon.getCustomName().getString() : "";
			if (!current.equals(nameBox.getValue())) {
				sendName();
			}
		}
		super.removed();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		xMouse = mouseX;
		yMouse = mouseY;
		DragonEntity dragon = menu.dragon();
		if (dragon != null) {
			for (int i = 0; i < orderButtons.size(); i++) {
				orderButtons.get(i).active = dragon.order().ordinal() != i;
			}
			abilityButton.active = dragon.dragonLevel() >= DragonEntity.ABILITY_LEVEL && dragon.abilityCooldown() == 0;
		}
		super.extractRenderState(graphics, mouseX, mouseY, a);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractBackground(graphics, mouseX, mouseY, a);
		graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos, topPos, 0F, 0F, imageWidth, imageHeight, 256, 256);
		DragonEntity dragon = menu.dragon();
		if (dragon != null) {
			float size = Math.max(dragon.getBbWidth(), dragon.getBbHeight());
			int scale = (int) Math.max(8, 26 / Math.max(0.4F, size));
			InventoryScreen.extractEntityInInventoryFollowsMouse(graphics, leftPos + 8, topPos + 18, leftPos + 89, topPos + 89,
				scale, 0.25F, xMouse, yMouse, dragon);
		}
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym) {
		graphics.text(font, title, titleLabelX, titleLabelY, 0xFFF2DDA0, false);
		graphics.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFFD8C8F0, false);
		DragonEntity dragon = menu.dragon();
		if (dragon == null) {
			return;
		}
		DragonStage stage = dragon.stage();
		DragonGenes g = dragon.genes();
		int color = 0xFF000000 | dragon.element().color();
		Component line1 = Component.translatable("screen.fantasydimensions.dragon_line1",
			Component.translatable("dragon_element.fantasydimensions." + dragon.element().id()),
			Component.translatable("dragon_stage.fantasydimensions." + stage.name().toLowerCase()), dragon.dragonLevel());
		graphics.text(font, line1, 11, 115, color, false);
		Component line2 = Component.translatable("screen.fantasydimensions.dragon_line2",
			Math.round(dragon.getHealth()), Math.round(dragon.getMaxHealth()),
			String.format("%.1f", dragon.getAttributeValue(Attributes.ATTACK_DAMAGE)),
			String.format("%.1f", dragon.breathDamage()), Math.round(dragon.getAttributeValue(Attributes.ARMOR)));
		graphics.text(font, line2, 11, 125, 0xFFE8E0FF, false);
		String stars = "★".repeat(g.stars()) + "☆".repeat(5 - g.stars());
		Component line3 = stage == DragonStage.ADULT
			? Component.translatable("screen.fantasydimensions.dragon_line3_adult", stars, dragon.experience(),
				DragonEntity.xpForNextLevel(dragon.dragonLevel()))
			: Component.translatable("screen.fantasydimensions.dragon_line3", stars, Math.round(dragon.stageProgress() * 100),
				dragon.experience(), DragonEntity.xpForNextLevel(dragon.dragonLevel()));
		graphics.text(font, line3, 11, 135, 0xFFF2DDA0, false);

		// stamina bar under the preview
		int w = Math.round(80 * dragon.stamina() / (float) DragonEntity.MAX_STAMINA);
		graphics.fill(8, 86, 8 + w, 88, color);
	}
}
