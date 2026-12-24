package lol.realcat.simpleclient.ui;

import java.util.ArrayList;
import java.util.List;
import lol.realcat.simpleclient.cosmetics.Skins;
import net.minecraft.client.render.vertex.BufferBuilder;

/** The skin page: your PNGs on the left, you wearing one on the right. */
final class SkinPage {
	/** Parts of a skin seen from the front: x and y on the body, width and height, then where the skin and its outer layer are on the picture. */
	private static final int[][] FRONT = {{4, 0, 8, 8, 8, 8, 40, 8}, {4, 8, 8, 12, 20, 20, 20, 36}, {0, 8, 4, 12, 44, 20, 44, 36}, {12, 8, 4, 12, 36, 52, 52, 52}, {4, 20, 4, 12, 4, 20, 4, 36}, {8, 20, 4, 12, 20, 52, 4, 52}};
	private final MenuScreen menu;
	private final Wardrobe wardrobe;

	SkinPage(MenuScreen menu, Wardrobe wardrobe) {
		this.menu = menu;
		this.wardrobe = wardrobe;
	}

	void draw() {
		int x = menu.px + MenuScreen.PAD, w = menu.split - menu.px - MenuScreen.PAD * 2, columns = 4, gap = 4, h = 72, from = menu.top + 8, foot = 26;
		double card = (w - (columns - 1) * gap) / (double) columns;
		// Null is the skin on your account.
		List<String> names = new ArrayList<>();
		names.add(null);
		names.addAll(Skins.names());
		String worn = Skins.wornName(), shown = worn;
		double y0 = menu.list("skins", x, from, w, menu.bottom - from - foot, (names.size() + columns - 1) / columns * (h + gap) + 4);
		for (int i = 0; i < names.size(); i++) {
			String name = names.get(i);
			double left = x + i % columns * (card + gap), top = y0 + i / columns * (h + gap);
			boolean on = name == null ? worn == null : name.equals(worn);
			if (wardrobe.card("skin" + name, name == null ? "Your account" : name, left, top, card, h, on, () -> Skins.wear(name))) shown = name;
			if (top <= menu.bottom && top + h >= from) figure(name == null ? Skins.own() : Skins.get(name), name != null, left + card / 2, top + 5, 50);
		}
		menu.endList("skins", Ui.PANEL);
		if (names.size() == 1) MenuScreen.paragraph("Add a skin PNG, 64x64 or 64x32, and you wear it right away. No relog.", x, from + h + 16, w, Ui.MUTED);

		double middle = menu.bottom - foot / 2.0 - 1, at = x;
		Type.SMALL.draw("Arms", at, middle, Ui.MUTED);
		at += Type.SMALL.width("Arms") + 9;
		for (String kind : Skins.ARMS) at += menu.word("arms", kind, at, middle, kind.equals(Skins.arms()), () -> Skins.arms(kind));
		double label = Type.SMALL.width("On everyone");
		menu.area(x + w - label - 28, middle - 9, label + 28, 18, () -> Skins.everyone(!Skins.everyone()));
		Type.SMALL.right("On everyone", x + w - 26, middle, Skins.everyone() ? Ui.TEXT : Ui.MUTED);
		menu.toggle("everyone", x + w - 21, middle - 6, Skins.everyone());

		String trying = shown;
		wardrobe.stage(shown == null ? "Your account" : shown, true, draw -> Skins.tryOn(trying, draw));
		int rx = menu.split, rw = menu.px + menu.pw - MenuScreen.PAD - rx;
		if (Skins.notice.isEmpty()) Type.SMALL.center("Only you see it", rx, rw, menu.bottom - 38, Ui.MUTED);
		else MenuScreen.paragraph(Skins.notice, rx, menu.bottom - 46, rw, Ui.ACCENT);
		menu.button("Add PNG", null, rx, menu.bottom - 28, (rw - 6) / 2.0, 18, true, Skins::pick);
		menu.button("Folder", null, rx + (rw + 6) / 2.0, menu.bottom - 28, (rw - 6) / 2.0, 18, false, () -> Wardrobe.openFolder(Skins.folder()));
	}

	/** A skin from the front, flat, {@code h} tall. */
	private static void figure(Skins.Skin skin, boolean pickArms, double middle, double y, double h) {
		double k = h / 32;
		boolean slim = pickArms ? Skins.slim(skin) : skin.thin();
		BufferBuilder out = Ui.begin(skin.texture());
		for (int layer = 0; layer < 2; layer++) for (int[] p : FRONT) {
			boolean arm = p[0] == 0 || p[0] == 12, thin = slim && arm;
			int wide = thin ? 3 : p[2], u = p[4 + layer * 2], v = p[5 + layer * 2];
			double left = p[0] + (thin && p[0] == 0 ? 1 : 0) - 8;
			Ui.quad(out, middle + left * k, y + p[1] * k, wide * k, p[3] * k, u / 64.0, v / 64.0, (u + wide) / 64.0, (v + p[3]) / 64.0, Ui.fade(0xFFFFFFFF));
		}
		Ui.end();
	}
}
