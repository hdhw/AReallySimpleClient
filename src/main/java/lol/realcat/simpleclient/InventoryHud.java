package lol.realcat.simpleclient;

import lol.realcat.simpleclient.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** The three rows of your inventory above the hotbar. */
public final class InventoryHud extends HudModule {
	private ItemStack[] sample;

	public InventoryHud() {
		super("inventory", "Inventory View", "Shows what is in your inventory without opening it", false, 0.99, 0.4);
	}

	@Override
	public int width() {
		return 9 * 18 + 2;
	}

	@Override
	public int height() {
		return 3 * 18 + 2;
	}

	@Override
	protected void draw(boolean preview) {
		Minecraft mc = Minecraft.getInstance();
		if (sample == null) {
			sample = new ItemStack[36];
			sample[9] = new ItemStack(Items.ENDER_PEARL, 16);
			sample[11] = new ItemStack(Items.GOLDEN_APPLE, 5);
			sample[21] = new ItemStack(Items.ARROW, 64);
			sample[34] = new ItemStack(Items.DIAMOND, 12);
		}
		ItemStack[] items = mc.player == null ? sample : mc.player.inventory.items;
		if (background.get()) Ui.panel(0, 0, width(), height(), Ui.HUD_BACKGROUND);
		GlStateManager.enableRescaleNormal();
		Lighting.turnOnGui();
		for (int i = 9; i < 36; i++) {
			if (items[i] == null) continue;
			int x = 2 + i % 9 * 18, y = 2 + (i / 9 - 1) * 18;
			mc.getItemRenderer().renderGuiItem(items[i], x, y);
			mc.getItemRenderer().renderGuiItemDecoration(Ui.font(), items[i], x, y);
		}
		Lighting.turnOff();
		GlStateManager.disableRescaleNormal();
	}
}
