package lol.realcat.simpleclient;

import java.lang.reflect.Method;
import lol.realcat.simpleclient.cosmetics.Cosmetic;
import lol.realcat.simpleclient.cosmetics.Cosmetics;
import lol.realcat.simpleclient.cosmetics.Cosmetics.Slot;
import lol.realcat.simpleclient.ui.Ui;
import net.minecraft.client.gui.screen.Screen;

/** Every cosmetic of one kind, drawn big, so a screenshot shows if one looks broken. */
final class Gallery extends Screen {
	private final Slot slot;
	private final float angle;
	private final int from;

	Gallery(Slot slot, float angle, int from) {
		this.slot = slot;
		this.angle = angle;
		this.from = from;
	}

	@Override
	public void render(int mouseX, int mouseY, float tickDelta) {
		try {
			Class<?> wardrobe = Class.forName("lol.realcat.simpleclient.ui.Wardrobe");
			var spin = wardrobe.getDeclaredField("spin");
			spin.setAccessible(true);
			spin.setFloat(null, angle);
			Method icon = wardrobe.getDeclaredMethod("icon", Cosmetic.class, int.class, int.class, float.class, boolean.class);
			icon.setAccessible(true);
			Ui.rect(0, 0, width, height, 0xFF3A3F4A);
			var items = Cosmetics.in(slot);
			for (int i = 0; i < 8 && from + i < items.size(); i++) {
				int x = width / 8 + i % 4 * width / 4, y = height / 4 + i / 4 * height / 2;
				icon.invoke(null, items.get(from + i), x, y, 3f, true);
				lol.realcat.simpleclient.ui.Type.BODY.center(items.get(from + i).name(), x - 50, 100, y + height / 4 - 10, Ui.TEXT);
			}
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}
}
