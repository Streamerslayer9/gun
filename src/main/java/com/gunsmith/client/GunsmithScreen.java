package com.gunsmith.client;

import com.gunsmith.Attachment;
import com.gunsmith.GunData;
import com.gunsmith.GunItem;
import com.gunsmith.GunLogic;
import com.gunsmith.GunsmithMenu;
import com.gunsmith.GunsmithRecipes;
import com.gunsmith.ModContent;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class GunsmithScreen extends AbstractContainerScreen<GunsmithMenu> {
	private static final String[] TABS = {"Guns", "Ammo", "Parts", "Modify"};
	private int tab;
	private int selected = -1;
	private Button craftButton;
	private String modifyState = "";

	public GunsmithScreen(GunsmithMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
		imageWidth = 256;
		imageHeight = 236;
	}

	@Override
	protected void init() {
		super.init();
		craftButton = null;
		for (int i = 0; i < TABS.length; i++) {
			int index = i;
			Button button = Button.builder(Component.literal(TABS[i]), b -> {
				tab = index;
				selected = -1;
				rebuildWidgets();
			}).bounds(leftPos + 6 + i * 61, topPos + 16, 60, 16).build();
			button.active = i != tab;
			addRenderableWidget(button);
		}
		if (tab == 3) initModify();
		else initCraft();
	}

	private void initCraft() {
		int shown = 0;
		for (int i = 0; i < GunsmithRecipes.ALL.size(); i++) {
			GunsmithRecipes.Recipe recipe = GunsmithRecipes.ALL.get(i);
			if (recipe.group().ordinal() != tab) continue;
			if (selected < 0) selected = i;
			int index = i;
			addRenderableWidget(Button.builder(new ItemStack(recipe.result()).getHoverName(), b -> selected = index)
					.bounds(leftPos + 6 + (shown % 2) * 82, topPos + 36 + (shown / 2) * 15, 80, 14).build());
			shown++;
		}
		craftButton = addRenderableWidget(Button.builder(Component.literal("Craft"), b -> click(selected))
				.bounds(leftPos + 176, topPos + 128, 74, 18).build());
	}

	private void initModify() {
		ItemStack held = held();
		modifyState = state();
		if (!(held.getItem() instanceof GunItem gun)) return;
		GunData data = GunItem.data(held);
		int shown = 0;
		for (Attachment a : Attachment.values()) {
			if (!a.fits(gun.type)) continue;
			boolean installed = data.has(a);
			int owned = GunLogic.count(minecraft.player, ModContent.ATTACHMENTS.get(a));
			String label = (installed ? "✔ " : "") + a.displayName + (installed ? "" : " (" + owned + ")");
			int id = installed ? GunsmithMenu.REMOVE_BASE + a.slot.ordinal() : GunsmithMenu.INSTALL_BASE + a.ordinal();
			Button button = Button.builder(Component.literal(label), b -> click(id))
					.bounds(leftPos + 6 + (shown % 2) * 123, topPos + 48 + (shown / 2) * 14, 121, 13)
					.tooltip(Tooltip.create(Component.literal(a.description + (installed ? " (click to remove)" : ""))))
					.build();
			button.active = installed || owned > 0 || minecraft.player.isCreative();
			addRenderableWidget(button);
			shown++;
		}
	}

	private ItemStack held() {
		return minecraft.player.getMainHandItem();
	}

	/** Changes whenever the modify tab needs new buttons. */
	private String state() {
		StringBuilder s = new StringBuilder(held().getItem().toString());
		s.append(GunItem.data(held()).parts());
		for (Attachment a : Attachment.values()) {
			s.append(',').append(GunLogic.count(minecraft.player, ModContent.ATTACHMENTS.get(a)));
		}
		return s.toString();
	}

	private void click(int id) {
		if (id >= 0) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		if (tab == 3 && !state().equals(modifyState)) rebuildWidgets();
		if (craftButton != null) craftButton.active = canCraft();
	}

	private boolean canCraft() {
		if (selected < 0) return false;
		if (minecraft.player.isCreative()) return true;
		return GunsmithRecipes.ALL.get(selected).costs().stream()
				.allMatch(c -> GunLogic.count(minecraft.player, c.item()) >= c.count());
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		super.render(g, mouseX, mouseY, partialTick);
		if (tab != 3 && selected >= 0) drawCosts(g);
		renderTooltip(g, mouseX, mouseY);
	}

	private void drawCosts(GuiGraphics g) {
		GunsmithRecipes.Recipe recipe = GunsmithRecipes.ALL.get(selected);
		int x = leftPos + 178;
		int y = topPos + 38;
		g.renderItem(new ItemStack(recipe.result()), x, y);
		g.drawString(font, "x" + recipe.count(), x + 20, y + 4, 0xFFFFFFFF);
		for (GunsmithRecipes.Cost cost : recipe.costs()) {
			y += 18;
			int have = GunLogic.count(minecraft.player, cost.item());
			g.renderItem(new ItemStack(cost.item()), x, y);
			g.drawString(font, have + "/" + cost.count(), x + 20, y + 4, have >= cost.count() ? 0xFF60FF60 : 0xFFFF6060);
		}
	}

	@Override
	protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
		g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF2B2E33);
		g.renderOutline(leftPos, topPos, imageWidth, imageHeight, 0xFFC08A30);
		for (var slot : menu.slots) {
			g.fill(leftPos + slot.x - 1, topPos + slot.y - 1, leftPos + slot.x + 17, topPos + slot.y + 17, 0xFF15171A);
		}
	}

	@Override
	protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
		g.drawString(font, title, 8, 5, 0xFFF0C060, false);
		if (tab == 3) {
			String text = held().getItem() instanceof GunItem
					? held().getHoverName().getString()
					: "Hold a gun in your hand to modify it";
			g.drawString(font, text, 8, 36, 0xFFFFFFFF, false);
		}
	}
}
