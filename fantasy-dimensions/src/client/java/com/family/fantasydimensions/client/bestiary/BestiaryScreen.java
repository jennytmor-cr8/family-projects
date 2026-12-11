package com.family.fantasydimensions.client.bestiary;

import com.family.fantasydimensions.FantasyDimensions;
import com.family.fantasydimensions.bestiary.Bestiary;
import com.family.fantasydimensions.dragon.DragonEntity;
import com.family.fantasydimensions.dragon.DragonStage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.lwjgl.glfw.GLFW;

/**
 * The Realm Bestiary: one spread per creature. Left page shows the creature (turns to follow the mouse),
 * right page its lore, where it lives and what it drops. Undiscovered creatures show only a hint.
 */
public class BestiaryScreen extends Screen {
	private static final Identifier TEXTURE = FantasyDimensions.id("textures/gui/bestiary.png");
	private static final int W = 240;
	private static final int H = 180;
	private static final int INK = 0xFF3A2448;
	private static final int FADED = 0xFF8A7898;
	/** Remembered between openings. */
	private static int lastPage;

	private final Map<Bestiary.Entry, LivingEntity> models = new HashMap<>();
	private int page;
	private int left;
	private int top;

	public BestiaryScreen() {
		super(Component.translatable("item.fantasydimensions.realm_bestiary"));
		this.page = Math.min(lastPage, Bestiary.ENTRIES.size() - 1);
	}

	@Override
	protected void init() {
		left = (width - W) / 2;
		top = (height - H) / 2;
		addRenderableWidget(new Arrow(left + 54, top + 160, false));
		addRenderableWidget(new Arrow(left + 168, top + 160, true));
	}

	public int page() {
		return page;
	}

	public void turn(int delta) {
		int n = Bestiary.ENTRIES.size();
		page = Math.floorMod(page + delta, n);
		lastPage = page;
		minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
			net.minecraft.sounds.SoundEvents.BOOK_PAGE_TURN, 1F));
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == GLFW.GLFW_KEY_RIGHT || event.key() == GLFW.GLFW_KEY_D) {
			turn(1);
			return true;
		}
		if (event.key() == GLFW.GLFW_KEY_LEFT || event.key() == GLFW.GLFW_KEY_A) {
			turn(-1);
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		if (scrollY != 0) {
			turn(scrollY < 0 ? 1 : -1);
			return true;
		}
		return false;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private LivingEntity model(Bestiary.Entry entry) {
		return models.computeIfAbsent(entry, e -> {
			Entity entity = e.type().create(minecraft.level, EntitySpawnReason.LOAD);
			if (entity != null) {
				entity.setId(-1000 - Bestiary.ENTRIES.indexOf(e)); // display-only entity, never added to the level
			}
			if (entity instanceof DragonEntity dragon) {
				dragon.setGrowth(DragonStage.ADULT.growthNeeded());
			}
			return entity instanceof LivingEntity living ? living : null;
		});
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractBackground(graphics, mouseX, mouseY, a);
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left, top, 0F, 0F, W, H, 256, 256);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractRenderState(graphics, mouseX, mouseY, a);
		Bestiary.Entry entry = Bestiary.ENTRIES.get(page);
		boolean known = minecraft.player != null && Bestiary.isDiscovered(minecraft.player, entry);
		String key = "bestiary.fantasydimensions." + entry.id();

		// left page: portrait, name, category
		if (known) {
			LivingEntity model = model(entry);
			if (model != null) {
				float size = Math.max(model.getBbWidth(), model.getBbHeight() * 0.9F) * model.getScale();
				int scale = (int) Math.max(6, Math.min(40, 44 / Math.max(0.3F, size)));
				InventoryScreen.extractEntityInInventoryFollowsMouse(graphics, left + 22, top + 24, left + 105, top + 110,
					scale, 0.0625F, mouseX, mouseY, model);
			}
		} else {
			graphics.pose().pushMatrix();
			graphics.pose().translate(left + 63, top + 60);
			graphics.pose().scale(4F, 4F);
			graphics.text(font, "?", -font.width("?") / 2, -4, 0x806A4A88, false);
			graphics.pose().popMatrix();
		}
		Component name = known ? entry.name() : Component.translatable("bestiary.fantasydimensions.unknown");
		centered(graphics, name, left + 63, top + 118, 100, INK);
		Component category = Component.translatable(entry.category().key());
		graphics.text(font, category, left + 63 - font.width(category) / 2, top + 130, entry.category().color, false);
		int found = minecraft.player == null ? 0 : (int) Bestiary.ENTRIES.stream()
			.filter(e -> Bestiary.isDiscovered(minecraft.player, e)).count();
		Component progress = Component.translatable("bestiary.fantasydimensions.progress", found, Bestiary.ENTRIES.size());
		graphics.text(font, progress, left + 63 - font.width(progress) / 2, top + 144, FADED, false);

		// right page: lore
		int x = left + 130;
		int y = top + 16;
		int width = 96;
		Component title = Component.translatable("bestiary.fantasydimensions.page", page + 1, Bestiary.ENTRIES.size());
		graphics.text(font, title, left + 177 - font.width(title) / 2, y, FADED, false);
		y += 13;
		if (known) {
			y = paragraph(graphics, Component.translatable(key + ".desc"), x, y, width, INK);
			y += 4;
			boolean ordinary = entry.category() != Bestiary.Category.DRAGON && entry.category() != Bestiary.Category.BOSS;
			if (ordinary && model(entry) != null) {
				LivingEntity m = model(entry);
				Component stats = Component.translatable("bestiary.fantasydimensions.stats", Math.round(m.getMaxHealth()),
					m.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? Math.round(m.getAttributeValue(Attributes.ATTACK_DAMAGE)) : 0);
				y = paragraph(graphics, stats, x, y, width, 0xFF8A3A3A);
				y += 4;
			}
			y = labelled(graphics, "bestiary.fantasydimensions.habitat", key + ".habitat", x, y, width);
			labelled(graphics, "bestiary.fantasydimensions.drops", key + ".drops", x, y + 4, width);
		} else {
			y = paragraph(graphics, Component.translatable("bestiary.fantasydimensions.undiscovered"), x, y, width, FADED);
			labelled(graphics, "bestiary.fantasydimensions.habitat", key + ".habitat", x, y + 6, width);
		}
	}

	private static final float TEXT_SCALE = 0.8F;

	/** Draws wrapped text at a slightly smaller size so a whole entry fits on the page; returns the next y. */
	private int paragraph(GuiGraphicsExtractor graphics, Component text, int x, int y, int width, int color) {
		List<FormattedCharSequence> lines = font.split(text, (int) (width / TEXT_SCALE));
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(TEXT_SCALE, TEXT_SCALE);
		int dy = 0;
		for (FormattedCharSequence line : lines) {
			if (y + (dy + 9) * TEXT_SCALE > top + 157) {
				break;
			}
			graphics.text(font, line, 0, dy, color, false);
			dy += 9;
		}
		graphics.pose().popMatrix();
		return y + Math.round(dy * TEXT_SCALE);
	}

	/** One line of text centred on {@code cx}, shrunk to fit {@code maxWidth}. */
	private void centered(GuiGraphicsExtractor graphics, Component text, int cx, int y, int maxWidth, int color) {
		int w = font.width(text);
		float scale = w > maxWidth ? (float) maxWidth / w : 1F;
		graphics.pose().pushMatrix();
		graphics.pose().translate(cx - w * scale / 2F, y + (1 - scale) * 4);
		graphics.pose().scale(scale, scale);
		graphics.text(font, text, 0, 0, color, false);
		graphics.pose().popMatrix();
	}

	private int labelled(GuiGraphicsExtractor graphics, String labelKey, String textKey, int x, int y, int width) {
		int after = paragraph(graphics, Component.translatable(labelKey), x, y, width, 0xFF7A3AB8);
		return paragraph(graphics, Component.translatable(textKey), x, after, width, INK);
	}

	/** Page-turn arrow drawn from the book sheet. */
	private final class Arrow extends AbstractButton {
		private final boolean next;

		Arrow(int x, int y, boolean next) {
			super(x, y, 18, 10, Component.translatable(next ? "bestiary.fantasydimensions.next" : "bestiary.fantasydimensions.prev"));
			this.next = next;
		}

		@Override
		public void onPress(InputWithModifiers input) {
			turn(next ? 1 : -1);
		}

		@Override
		protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
			graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, getX(), getY(), next ? 0F : 20F, isHoveredOrFocused() ? 196F : 184F,
				18, 10, 256, 256);
		}

		@Override
		protected void updateWidgetNarration(NarrationElementOutput output) {
			defaultButtonNarrationText(output);
		}
	}
}
