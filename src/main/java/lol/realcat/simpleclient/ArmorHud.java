package lol.realcat.simpleclient;

import java.util.ArrayList;
import java.util.List;
import lol.realcat.simpleclient.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public final class ArmorHud extends HudModule {
	private static final int ROW = 17;
	private List<ItemStack> items = List.of();
	private List<ItemStack> sample;

	public ArmorHud() {
		super("armor", "Armor Status", "Shows your armor, held item and what durability is left", true, 0.99, 0.98);
	}

	@Override
	public void tick(Minecraft mc) {
		List<ItemStack> next = new ArrayList<>();
		for (int slot = 3; slot >= 0; slot--) next.add(mc.player.inventory.getArmor(slot));
		next.add(mc.player.inventory.getSelectedItem());
		next.removeIf(s -> s == null);
		items = next;
	}

	@Override
	public boolean hasContent() {
		return !items.isEmpty();
	}

	@Override
	public int width() {
		return 46;
	}

	@Override
	public int height() {
		return 5 * ROW + 1;
	}

	@Override
	protected void draw(boolean preview) {
		if (sample == null) sample = List.of(new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.DIAMOND_CHESTPLATE),
				new ItemStack(Items.DIAMOND_LEGGINGS), new ItemStack(Items.DIAMOND_BOOTS), new ItemStack(Items.DIAMOND_SWORD));
		List<ItemStack> shown = items.isEmpty() ? sample : items;
		int top = height() - shown.size() * ROW - 1, y = top + 1;
		if (background.get()) Ui.panel(0, top, width(), height() - top, Ui.HUD_BACKGROUND);
		GlStateManager.enableRescaleNormal();
		Lighting.turnOnGui();
		for (ItemStack stack : shown) {
			Minecraft.getInstance().getItemRenderer().renderGuiItem(stack, 1, y);
			y += ROW;
		}
		Lighting.turnOff();
		GlStateManager.disableRescaleNormal();
		y = top + 1;
		for (ItemStack stack : shown) {
			if (stack.isDamageable()) {
				int left = stack.getMaxDamage() - stack.getDamage();
				Ui.shadowText(String.valueOf(left), 20, y + 4, left * 5 < stack.getMaxDamage() ? 0xFFFF5A5F : Colors.of(color.get()));
			}
			y += ROW;
		}
	}
}
