package lol.realcat.whisker.ui;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import lol.realcat.whisker.Colors;
import lol.realcat.whisker.HudModule;
import lol.realcat.whisker.Module;
import lol.realcat.whisker.Module.Category;
import lol.realcat.whisker.Modules;
import lol.realcat.whisker.Setting;
import lol.realcat.whisker.Whisker;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.platform.GlStateManager;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** The menu: two floating panels under a row of pages. What you pick on the left is shown and set up on the right. */
public final class MenuScreen extends Panel {
	static final int GAP = 8, PAD = 10, BAR = 38, ROUND = 14;
	private static final List<String> PAGES = List.of("Mods", "Wardrobe", "Profiles");
	private static String page = "Mods";
	/** The category shown, or null for all of them. */
	private static Category filter;
	private static Module picked = Modules.ALL.getFirst();

	private final Wardrobe wardrobe = new Wardrobe(this);
	private boolean bindingKey, opened;
	private Runnable slider;
	private String notice = "";
	/** The whole menu, the top of both panels, and where the right one starts. */
	int px, pw, top, bottom, split;

	public MenuScreen(Screen parent) {
		super(parent);
	}

	public static void showCosmetics() {
		page = "Wardrobe";
	}

	/** Opens on one feature's settings. */
	static void show(Module m) {
		page = "Mods";
		picked = m;
	}

	@Override
	protected float scale() {
		return Math.max(1.5f, Math.min(minecraft.width / 760f, minecraft.height / 428f));
	}

	@Override
	public void init() {
		Keyboard.enableRepeatEvents(true);
		pw = Math.min(width - 24, 690);
		px = (width - pw) / 2;
		int ph = Math.min(height - 16, 390);
		top = (height - ph) / 2 + BAR;
		bottom = top + ph - BAR;
		split = px + pw - Math.max(212, pw * 36 / 100);
		if (!opened) jump("open", 0);
		opened = true;
	}

	@Override
	public void removed() {
		Keyboard.enableRepeatEvents(false);
		Whisker.save();
	}

	@Override
	protected void draw() {
		float open = ease("open", 1);
		if (minecraft.world == null) TitleScene.draw(width, height);
		Ui.alpha = open;
		Ui.rect(0, 0, width, height, 0xA6080510);
		if (slider != null && !Mouse.isButtonDown(0)) slider = null;
		if (slider != null) slider.run();
		bar((1 - open) * -12);
		// The two halves slide together as the menu opens.
		float apart = (1 - open) * 16;
		half(px - apart, split - GAP - px);
		half(split + apart, px + pw - split);
		cat(px + 14 - apart, top - 29);
		Ui.alpha = open * ease("page", 1);
		switch (page) {
			case "Mods" -> mods();
			case "Wardrobe" -> wardrobe.draw();
			default -> profiles();
		}
	}

	private void half(double x, double w) {
		Ui.shadow(x, top + 5, w, bottom - top, 18, 0x90000000);
		Ui.outlined(x, top, w, bottom - top, ROUND, Ui.PANEL, Ui.LINE);
	}

	private void bar(float lift) {
		double y = top - BAR + 2 + lift;
		Type.TITLE.draw("Whisker", px + 58, y + 14, Ui.TEXT);
		int tab = 88, w = PAGES.size() * tab + 6;
		double x = (width - w) / 2.0, at = ease("dock", PAGES.indexOf(page));
		Ui.outlined(x, y, w, 28, 14, Ui.PANEL, Ui.LINE);
		Ui.round(x + 3 + at * tab, y + 3, tab, 22, 11, Ui.ACCENT, Ui.ROSE);
		for (int i = 0; i < PAGES.size(); i++) {
			String name = PAGES.get(i);
			double left = x + 3 + i * tab;
			float on = (float) Math.max(0, 1 - Math.abs(at - i)), hover = ease("dock" + name, area(left, y, tab, 28, () -> go(name)));
			int ink = Ui.mix(Ui.mix(Ui.MUTED, Ui.TEXT, hover), Ui.ON_ACCENT, on);
			double start = left + (tab - 16 - Type.STRONG.width(name)) / 2;
			Icon.draw(name, start, y + 8.5, 11, ink);
			Type.STRONG.draw(name, start + 16, y + 14, ink);
		}
		iconButton("close", px + pw - 24, y + 2, 24, () -> minecraft.openScreen(parent));
		iconButton("move", px + pw - 54, y + 2, 24, () -> minecraft.openScreen(new HudEditorScreen(this)));
		if (Ui.inside(mx, my, px + pw - 54, y + 2, 24, 24)) Type.SMALL.right("Move HUD", px + pw - 60, y + 14, Ui.TEXT);
	}

	/** Sits on the left panel, blinks and flicks its tail. */
	private void cat(double x, double y) {
		long now = System.currentTimeMillis();
		int fur = Ui.tint(Ui.LINE, 0.12);
		GlStateManager.pushMatrix();
		GlStateManager.translated(x + 25, y + 27, 0);
		GlStateManager.rotatef((float) Math.sin(now / 700.0) * 9, 0, 0, 1);
		Icon.draw("tail", -3, -19, 22, fur);
		GlStateManager.popMatrix();
		Icon.draw("cat", x, y, 30, fur);
		double lid = now % 4300 < 140 ? 0.6 : 2.6;
		Ui.round(x + 10.4, y + 10.6 - lid / 2, 2.4, lid, 1.2, Ui.ACCENT);
		Ui.round(x + 17.2, y + 10.6 - lid / 2, 2.4, lid, 1.2, Ui.ACCENT);
	}

	private void go(String name) {
		if (!name.equals(page)) jump("page", 0);
		page = name;
		notice = "";
		bindingKey = false;
		stopTyping();
	}

	private static String label(Category c) {
		return switch (c) { case HUD -> "HUD"; case PVP -> "PvP"; case CHAT -> "Chat"; case FUN -> "Fun"; case VISUAL -> "Visual"; case PERFORMANCE -> "Speed"; };
	}

	private void mods() {
		int x = px + PAD, w = split - GAP - px - PAD * 2 - 4;
		TextFieldWidget search = field("search", 32);
		String query = search.getText().toLowerCase(Locale.ROOT).strip();
		input(search, "search", "Search " + Modules.ALL.size() + " mods", x, top + PAD, w + 4, 22);

		double at = x;
		at += chip("filter", "All", at, top + 40, 18, filter == null, () -> filter(null)) + 4;
		for (Category c : Category.values()) at += chip("filter", label(c), at, top + 40, 18, filter == c, () -> filter(c)) + 4;

		List<Module> shown = Modules.ALL.stream().filter(m -> (query.isEmpty() ? filter == null || m.category == filter : (m.name + " " + m.description).toLowerCase(Locale.ROOT).contains(query))).toList();
		int columns = Math.max(1, w / 140), gap = 6, h = 32, listTop = top + 66;
		double tile = (w - (columns - 1) * gap) / (double) columns, content = (shown.size() + columns - 1) / columns * (h + gap) + 4;
		if (shown.isEmpty()) Type.BODY.center("No mod is called \"" + Type.BODY.fit(query, 120) + "\". Try another word.", x, w, listTop + 40, Ui.MUTED);
		double y0 = list("mods", x, listTop, w, bottom - listTop - 1, content);
		for (int i = 0; i < shown.size(); i++) {
			double y = y0 + i / columns * (h + gap);
			if (y < bottom && y + h > listTop) tile(shown.get(i), x + i % columns * (tile + gap), y, tile, h);
		}
		endList("mods", Ui.PANEL);
		inspector(picked);
	}

	private void filter(Category c) {
		filter = c;
		field("search", 32).setText("");
		toTop("mods");
	}

	private void tile(Module m, double x, double y, double w, double h) {
		float hover = ease("tile" + m.id, area(x, y, w, h, () -> pick(m))), on = ease("on" + m.id, m.enabled()), chosen = ease("picked" + m.id, m == picked);
		Ui.outlined(x, y, w, h, 9, Ui.mix(Ui.CARD, Ui.CARD_HOVER, Math.max(hover, chosen)), Ui.mix(Ui.mix(Ui.CARD, Ui.LINE, hover), Ui.ACCENT, chosen));
		Ui.round(x + 5, y + 5, h - 10, h - 10, 6, Ui.mix(Ui.SIDE, Ui.ACCENT, on), Ui.mix(Ui.SIDE, Ui.ROSE, on));
		Icon.draw(m.id, x + 10, y + 10, h - 20, Ui.mix(Ui.MUTED, Ui.ON_ACCENT, on));
		double room = w - h - 32;
		String key = m.key == Module.NO_KEY ? "" : Whisker.keyName(m.key);
		Type.BODY.draw(Type.BODY.fit(m.name, room), x + h + 2, y + h / 2 - (key.isEmpty() ? 0 : 5), Ui.mix(Ui.MUTED, Ui.TEXT, Math.max(on, hover)));
		if (!key.isEmpty()) Type.SMALL.draw(Type.SMALL.fit(key, room), x + h + 2, y + h / 2 + 6, Ui.MUTED);
		area(x + w - 32, y, 32, h, () -> m.setEnabled(!m.enabled()));
		toggle("switch" + m.id, x + w - 28, y + h / 2 - 6, m.enabled());
	}

	private void pick(Module m) {
		if (m != picked) {
			jump("inspect", 0);
			toTop("settings");
		}
		picked = m;
		bindingKey = false;
	}

	/** The right half: what the feature looks like, and everything you can change about it. */
	private void inspector(Module m) {
		int x = split + PAD, w = px + pw - split - PAD * 2;
		float before = Ui.alpha, on = ease("on" + m.id, m.enabled());
		Ui.alpha = before * ease("inspect", 1);
		Ui.round(x, top + PAD, w, 84, 9, Ui.mix(Ui.SIDE, Ui.tint(Ui.CARD, 0.28), on), Ui.mix(Ui.SIDE, Ui.tint(Ui.SIDE, 0.12), on));
		sample(m, x, top + PAD, w, 84, on);
		int y = top + PAD + 84;
		Type.TITLE.draw(Type.TITLE.fit(m.name, w - 34), x, y + 17, Ui.TEXT);
		area(x, y + 5, w, 24, () -> m.setEnabled(!m.enabled()));
		toggle("switch" + m.id, x + w - 21, y + 11, m.enabled());
		double line = y + 35;
		for (String text : Type.SMALL.wrap(m.description, w, 2)) {
			Type.SMALL.draw(text, x, line, Ui.MUTED);
			line += 10;
		}

		int from = (int) line + 1, visible = bottom - from - 2;
		double content = 28 + 30;
		for (Setting<?> s : m.settings) content += height(s, w);
		double at = list("settings", x, from, w, visible, content);
		row(x, at, w, m.holdKey ? "Hold key" : "Toggle key");
		button(bindingKey ? "Press a key" : Whisker.keyName(m.key), null, x + w - 82, at + 5, 82, 18, bindingKey, () -> bindingKey = !bindingKey);
		at += 28;
		for (Setting<?> s : m.settings) {
			setting(m, s, x, at, w);
			at += height(s, w);
		}
		button("Reset to default", null, x, at + 6, w, 20, false, () -> {
			boolean was = m.enabled();
			m.reset();
			m.setEnabled(was);
			stopTyping();
		});
		endList("settings", Ui.PANEL);
		Ui.alpha = before;
	}

	/** A label over a hairline, so settings read as one list. */
	private void row(double x, double y, double w, String label) {
		Ui.round(x, y, w, 1 / Ui.unit(), 0, Ui.LINE);
		Type.BODY.draw(Type.BODY.fit(label, w - 40), x, y + 14, Ui.TEXT);
	}

	private double height(Setting<?> s, double w) {
		return switch (s) {
			case Setting.Bool b -> 28;
			case Setting.Num n -> 38;
			case Setting.Text t -> 52;
			case Setting.Choice c -> Colors.isColor(c) ? 28 : 28 + 22 * chips(c, 0, 0, w, false);
		};
	}

	private void setting(Module m, Setting<?> s, double x, double y, double w) {
		String key = m.id + s.name;
		row(x, y, w, s.name);
		switch (s) {
			case Setting.Bool b -> {
				area(x, y, w, 28, () -> b.set(!b.get()));
				toggle("set" + key, x + w - 21, y + 8, b.get());
			}
			case Setting.Choice c -> {
				if (!Colors.isColor(c)) {
					chips(c, x, y + 26, w, true);
					return;
				}
				double left = x + w - c.options.size() * 16 + 1;
				for (String option : c.options) {
					boolean hover = area(left - 1, y + 6, 15, 16, () -> c.set(option));
					swatch(left, y + 7.5, 12, Colors.of(option), Ui.PANEL, option.equals(c.get()), hover);
					left += 16;
				}
			}
			case Setting.Num n -> {
				double share = (n.get() - n.min) / (n.max - n.min);
				boolean hover = area(x, y + 4, w, 32, () -> slider = () -> n.set(n.min + Math.clamp((mx - x - 5) / (w - 10), 0.0, 1.0) * (n.max - n.min)));
				double knob = x + 5 + (w - 10) * ease("num" + key, (float) share), size = 11 + 2 * ease("knob" + key, hover);
				Ui.round(x, y + 25, w, 4, 2, Ui.LINE);
				Ui.round(x, y + 25, knob - x, 4, 2, Ui.ACCENT, Ui.ROSE);
				Ui.round(knob - size / 2, y + 27 - size / 2, size, size, size / 2, 0xFFFFFFFF);
				Type.BODY.right(n.step >= 1 ? String.valueOf(n.get().intValue()) : String.format(Locale.ROOT, "%.1f", n.get()), x + w, y + 14, Ui.MUTED);
			}
			case Setting.Text t -> {
				TextFieldWidget f = field(t, Setting.Text.MAX);
				if (f.isFocused()) t.set(f.getText());
				else if (!f.getText().equals(t.get())) f.setText(t.get());
				input(f, null, "Click to type", x, y + 25, w, 20);
			}
		}
	}

	/** Lays the options out in rows and says how many rows that took. */
	private int chips(Setting.Choice c, double x, double y, double w, boolean draw) {
		double at = 0;
		int rows = 1;
		for (String option : c.options) {
			double wide = Type.BODY.width(option) + 16;
			if (at > 0 && at + wide > w) {
				at = 0;
				rows++;
			}
			if (draw) chip(c, option, x + at, y + (rows - 1) * 22, 18, option.equals(c.get()), () -> c.set(option));
			at += wide + 4;
		}
		return rows;
	}

	/** The real HUD element, crosshair or chat line where there is one, otherwise a picture. */
	private void sample(Module m, double x, double y, double w, double h, float on) {
		String chat = null, you = minecraft.getSession().getUsername();
		if (m == Modules.KILL_SAY) chat = "<" + you + "> " + Modules.KILL_LINES.get().split("\\|")[0].strip().replace("{victim}", "Steve");
		else if (m == Modules.AUTO_GG) chat = "<" + you + "> " + Modules.GG_MESSAGE.get();
		else if (m == Modules.NAME_PING) chat = "<Steve> hi " + you + "!";
		else if (m == Modules.CHAT_TIME) chat = "\u00a77[18:42]\u00a7r <Steve> hi";
		if (m instanceof HudModule hud) {
			double k = sharp(Math.min(2, Math.min((w - 20) / hud.width(), (h - 12) / hud.height())));
			hud.sample(Ui.snap(x + (w - hud.width() * k) / 2), Ui.snap(y + (h - hud.height() * k) / 2), k);
		} else if (chat != null) {
			double k = sharp(Math.min(1, (w - 24) / Ui.font().getWidth(chat))), wide = Ui.font().getWidth(chat) * k;
			Ui.round(x + (w - wide) / 2 - 5, y + h / 2 - 5 - 4 * k, wide + 10, 10 + 8 * k, 4, 0x80000000);
			GlStateManager.pushMatrix();
			GlStateManager.translated(Ui.snap(x + (w - wide) / 2), Ui.snap(y + h / 2 - 4 * k), 0);
			GlStateManager.scaled(k, k, 1);
			Ui.shadowText(chat, 0, 0, 0xFFFFFFFF);
			GlStateManager.popMatrix();
		} else if (m == Modules.CROSSHAIR) {
			GlStateManager.pushMatrix();
			GlStateManager.translated(x + w / 2, y + h / 2, 0);
			GlStateManager.scaled(2, 2, 1);
			Whisker.crosshair(0, 0);
			GlStateManager.popMatrix();
		} else {
			int ink = m.settings.stream().filter(s -> s instanceof Setting.Choice c && Colors.isColor(c)).map(s -> Colors.of(((Setting.Choice) s).get())).findFirst().orElse(Ui.ACCENT);
			Icon.draw(m.id, x + w / 2 - 20, y + h / 2 - 20, 40, Ui.mix(Ui.MUTED, ink, on));
		}
	}

	/** Whole pixels keep Minecraft's font sharp. */
	private static double sharp(double fit) {
		double whole = Math.floor(fit * Ui.unit()) / Ui.unit();
		return whole > 0 ? whole : fit;
	}

	private void profiles() {
		int x = px + PAD, w = split - GAP - px - PAD * 2 - 4;
		TextFieldWidget name = field("profile", 32);
		input(name, null, "New profile name", x, top + PAD, w - 80, 22);
		button("Create", "plus", x + w + 4 - 80, top + PAD, 80, 22, true, () -> run(() -> {
			Whisker.profiles.switchTo(name.getText().strip());
			name.setText("");
		}, "Created"));
		List<String> names;
		try {
			names = Whisker.profiles.names();
		} catch (IOException e) {
			names = List.of(Whisker.profiles.active());
		}
		int from = top + PAD + 30;
		double y = list("profiles", x, from, w, bottom - from - 1, names.size() * 38 + 4);
		for (String each : names) {
			boolean on = each.equals(Whisker.profiles.active());
			float hover = ease("profile" + each, area(x, y, w, 32, () -> run(() -> Whisker.profiles.switchTo(each), "Switched to " + each)));
			Ui.outlined(x, y, w, 32, 9, Ui.mix(Ui.CARD, Ui.CARD_HOVER, hover), on ? Ui.ACCENT : Ui.mix(Ui.CARD, Ui.LINE, hover));
			Icon.draw("Profiles", x + 10, y + 10, 12, on ? Ui.ACCENT : Ui.MUTED);
			(on ? Type.STRONG : Type.BODY).draw(Type.STRONG.fit(each, w - 90), x + 30, y + 16, Ui.TEXT);
			if (on) Type.SMALL.right("In use", x + w - 10, y + 16, Ui.ACCENT);
			y += 38;
		}
		endList("profiles", Ui.PANEL);

		int rx = split + PAD, rw = px + pw - split - PAD * 2, ry = top + PAD;
		Type.TITLE.draw(Type.TITLE.fit(Whisker.profiles.active(), rw), rx, ry + 10, Ui.TEXT);
		long on = Modules.ALL.stream().filter(Module::enabled).count();
		Type.SMALL.draw(notice.isEmpty() ? on + " of " + Modules.ALL.size() + " mods on" : Type.SMALL.fit(notice, rw), rx, ry + 27, notice.isEmpty() ? Ui.MUTED : Ui.ACCENT);
		row(rx, ry + 42, rw, "Menu color");
		int saved = 0;
		for (int i = 0; i < Ui.THEMES.length; i++) if (Ui.THEMES[i][0] == Ui.ACCENT) saved = i;
		for (int i = 0; i < Ui.THEMES.length; i++) {
			double sx = rx + 2 + i * 26, sy = ry + 70;
			String id = String.valueOf(i);
			swatch(sx, sy, 18, Ui.THEMES[i][1], Ui.PANEL, i == saved, area(sx - 2, sy - 2, 22, 22, () -> Whisker.profiles.cosmetics.put("theme", id)));
			Ui.round(sx, sy, 18, 18, 9, Ui.THEMES[i][0], Ui.THEMES[i][1]);
		}
		row(rx, ry + 102, rw, "Share this profile");
		button("Copy", "copy", rx, ry + 128, (rw - 6) / 2.0, 22, false, () -> {
			setClipboard(Whisker.profiles.export());
			notice = "Copied " + Whisker.profiles.active();
		});
		button("Paste", "paste", rx + (rw + 6) / 2.0, ry + 128, (rw - 6) / 2.0, 22, false, () -> run(() -> {
			Whisker.profiles.importJson(getClipboard());
			Whisker.profiles.save();
		}, "Pasted into " + Whisker.profiles.active()));
		double line = ry + 162;
		for (String text : Type.SMALL.wrap("Copy puts every setting and cosmetic on your clipboard as text. Paste replaces the ones in this profile.", rw, 4)) {
			Type.SMALL.draw(text, rx, line, Ui.MUTED);
			line += 10;
		}
	}

	private interface FileAction {
		void run() throws IOException;
	}

	private void run(FileAction action, String done) {
		try {
			action.run();
			notice = done;
		} catch (IOException e) {
			notice = e.getMessage();
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		if (bindingKey && button != 0) {
			picked.key = button - 100;
			bindingKey = false;
			return;
		}
		stopTyping();
		super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	protected void keyPressed(char chr, int key) {
		TextFieldWidget typing = typing();
		if (bindingKey) {
			picked.key = key == Keyboard.KEY_ESCAPE ? Module.NO_KEY : key;
			bindingKey = false;
		} else if (typing != null && (key == Keyboard.KEY_ESCAPE || key == Keyboard.KEY_RETURN)) {
			stopTyping();
		} else if (typing != null) {
			typing.keyPressed(chr, key);
			if (typing == field("search", 32)) toTop("mods");
		} else if (key == Keyboard.KEY_ESCAPE || key == Whisker.MENU_KEY) {
			minecraft.openScreen(parent);
		} else if (page.equals("Mods") && chr > ' ') {
			TextFieldWidget search = field("search", 32);
			search.setFocused(true);
			search.keyPressed(chr, key);
			toTop("mods");
		}
	}
}
