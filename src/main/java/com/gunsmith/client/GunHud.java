package com.gunsmith.client;

import com.gunsmith.Attachment;
import com.gunsmith.GunData;
import com.gunsmith.GunItem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

public final class GunHud {
	private static final int[] COLORS = {0xFFFF3030, 0xFF30FF50, 0xFF30D0FF, 0xFFFFE030};

	public static void render(GuiGraphics g, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		if (client.options.hideGui || !GunsmithClient.holdingGun()) return;
		ItemStack stack = client.player.getMainHandItem();
		GunItem gun = (GunItem) stack.getItem();
		GunData data = GunItem.data(stack);
		int width = g.guiWidth();
		int height = g.guiHeight();
		int x = width / 2;
		int y = height / 2;

		boolean firstPerson = client.options.getCameraType().isFirstPerson();
		if (GunsmithClient.aiming && firstPerson) {
			if (data.has(Attachment.SCOPE)) scopeMask(g, width, height);
			reticle(g, x, y, data);
		} else {
			// Hip-fire crosshair that widens with spread.
			int gap = 2 + Math.round(gun.spread(data, false));
			g.fill(x - gap - 4, y, x - gap, y + 1, 0xFFFFFFFF);
			g.fill(x + gap + 1, y, x + gap + 5, y + 1, 0xFFFFFFFF);
			g.fill(x, y - gap - 4, x + 1, y - gap, 0xFFFFFFFF);
			g.fill(x, y + gap + 1, x + 1, y + gap + 5, 0xFFFFFFFF);
		}

		String ammo = data.ammo() + " / " + gun.capacity(data);
		String status = client.player.getCooldowns().isOnCooldown(gun) ? "Reloading..." : data.type().displayName;
		g.drawString(client.font, ammo, width - client.font.width(ammo) - 10, height - 32, 0xFFFFFFFF);
		g.drawString(client.font, status, width - client.font.width(status) - 10, height - 20, data.type().color);
	}

	/** Four styles (dot, cross, circle, chevron), cycled with the reticle key when a sight is fitted. */
	private static void reticle(GuiGraphics g, int x, int y, GunData data) {
		if (data.part(Attachment.Slot.SIGHT) == null) {
			g.fill(x, y, x + 1, y + 1, 0xFFFFFFFF);
			return;
		}
		int color = COLORS[Math.floorMod(data.reticle(), 4)];
		switch (Math.floorMod(data.reticle(), 4)) {
			case 0 -> g.fill(x - 1, y - 1, x + 2, y + 2, color);
			case 1 -> {
				g.fill(x - 7, y, x - 2, y + 1, color);
				g.fill(x + 3, y, x + 8, y + 1, color);
				g.fill(x, y - 7, x + 1, y - 2, color);
				g.fill(x, y + 3, x + 1, y + 8, color);
				g.fill(x, y, x + 1, y + 1, color);
			}
			case 2 -> {
				for (int a = 0; a < 360; a += 8) {
					int px = x + (int) Math.round(Math.cos(Math.toRadians(a)) * 8);
					int py = y + (int) Math.round(Math.sin(Math.toRadians(a)) * 8);
					g.fill(px, py, px + 1, py + 1, color);
				}
				g.fill(x, y, x + 1, y + 1, color);
			}
			default -> {
				for (int i = 0; i < 6; i++) {
					g.fill(x - i, y + i, x - i + 1, y + i + 2, color);
					g.fill(x + i, y + i, x + i + 1, y + i + 2, color);
				}
			}
		}
	}

	private static void scopeMask(GuiGraphics g, int width, int height) {
		int cx = width / 2;
		int cy = height / 2;
		int radius = (int) (height * 0.42);
		for (int row = 0; row < height; row++) {
			int dy = row - cy;
			if (Math.abs(dy) >= radius) {
				g.fill(0, row, width, row + 1, 0xFF000000);
			} else {
				int half = (int) Math.sqrt(radius * radius - dy * dy);
				g.fill(0, row, cx - half, row + 1, 0xFF000000);
				g.fill(cx + half, row, width, row + 1, 0xFF000000);
			}
		}
		g.fill(cx - radius, cy, cx - 12, cy + 1, 0xC0000000);
		g.fill(cx + 12, cy, cx + radius, cy + 1, 0xC0000000);
		g.fill(cx, cy + 12, cx + 1, cy + radius, 0xC0000000);
	}
}
