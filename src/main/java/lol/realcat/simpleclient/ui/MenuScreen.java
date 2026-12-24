package lol.realcat.simpleclient.ui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lol.realcat.simpleclient.ChatTools;
import lol.realcat.simpleclient.Colors;
import lol.realcat.simpleclient.HudModule;
import lol.realcat.simpleclient.Module;
import lol.realcat.simpleclient.Module.Category;
import lol.realcat.simpleclient.Modules;
import lol.realcat.simpleclient.Setting;
import lol.realcat.simpleclient.SimpleClient;
import lol.realcat.simpleclient.cosmetics.Skins;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.platform.GlStateManager;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** The menu: one small window. A mod's settings open in place of the list. */
public final class MenuScreen extends Panel {
	static final int PAD = 12, BAR = 30, ROUND = 12, ROW = 22;
	private static final List<String> PAGES = List.of("Mods", "Wardrobe", "Skin", "Waypoints", "Profiles");
	private static String page = "Mods";
	/** The category shown, or null for all of them. */
	private static Category filter;
	/** The mod whose settings are open, or null for the list. */
	private static Module picked;

	private final Wardrobe wardrobe = new Wardrobe(this);
	private final SkinPage skins = new SkinPage(this, wardrobe);
	private final WaypointPage waypoints = new WaypointPage(this);
	private boolean bindingKey, opened;
	private Runnable slider;
	private String notice = "";
	private int ticks;
	/** The window, where its content starts, and where the right column starts on pages that have one. */
	int px, pw, top, bottom, split;

	public MenuScreen(Screen parent) {
		super(parent);
	}

	public static void showCosmetics() {
		page = "Wardrobe";
	}

	/** Opens on one mod's settings. */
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
		pw = Math.min(width - 16, 400);
		px = (width - pw) / 2;
		int ph = Math.min(height - 40, 264);
		top = (height - ph) / 2 + BAR + 8;
		bottom = top + ph - BAR;
		split = px + pw - 136;
		if (!opened) jump("open", 0);
		opened = true;
	}

	@Override
	public void removed() {
		Keyboard.enableRepeatEvents(false);
		picked = null;
		SimpleClient.save();
	}

	@Override
	protected void draw() {
		float open = ease("open", 1);
		if (minecraft.world == null) TitleScene.draw(width, height);
		Ui.alpha = open;
		Ui.rect(0, 0, width, height, 0x80080510);
		if (slider != null && !Mouse.isButtonDown(0)) slider = null;
		if (slider != null) slider.run();
		int y = top - BAR;
		Ui.shadow(px, y + 4, pw, bottom - y, 16, 0x90000000);
		Ui.outlined(px, y, pw, bottom - y, ROUND, Ui.PANEL, Ui.LINE);
		header(y);
		Ui.alpha = open * ease("page", 1);
		switch (page) {
			case "Mods" -> mods();
			case "Wardrobe" -> wardrobe.draw();
			case "Skin" -> skins.draw();
			case "Waypoints" -> waypoints.draw();
			default -> profiles();
		}
	}

	private void header(int y) {
		double at = px + PAD, middle = y + BAR / 2.0;
		for (String name : PAGES) {
			double w = Type.STRONG.width(name);
			float hover = ease("tab" + name, area(at - 6, y, w + 12, BAR, () -> go(name))), on = ease("tabOn" + name, name.equals(page));
			Type.STRONG.draw(name, at, middle, Ui.mix(Ui.MUTED, Ui.TEXT, Math.max(on, hover)));
			Ui.round(at, y + BAR - 2, w, 2, 1, Ui.clear(Ui.ACCENT, on), Ui.clear(Ui.ROSE, on));
			at += w + 16;
		}
		Ui.round(px + 1, y + BAR, pw - 2, 1 / Ui.unit(), 0, Ui.LINE);
		iconButton("close", px + pw - 26, middle - 8, 16, () -> minecraft.openScreen(parent));
		iconButton("move", px + pw - 46, middle - 8, 16, () -> minecraft.openScreen(new HudEditorScreen(this)));
		if (Ui.inside(mx, my, px + pw - 46, middle - 8, 16, 16)) Type.SMALL.right("Move HUD", px + pw - 51, middle, Ui.TEXT);
	}

	private void go(String name) {
		if (!name.equals(page) || picked != null) jump("page", 0);
		page = name;
		picked = null;
		notice = "";
		bindingKey = false;
		stopTyping();
	}

	private static String label(Category c) {
		return switch (c) { case HUD -> "HUD"; case PVP -> "PvP"; case CHAT -> "Chat"; case FUN -> "Fun"; case VISUAL -> "Visual"; case PERFORMANCE -> "Speed"; case TOOLS -> "Tools"; };
	}

	private void mods() {
		if (picked != null) {
			settings(picked);
			return;
		}
		int x = px + PAD, w = pw - PAD * 2;
		TextFieldWidget search = field("search", 32);
		String query = search.getText().toLowerCase(Locale.ROOT).strip();
		input(search, "search", "Search " + Modules.ALL.size() + " mods", x, top + 8, 112, 18);
		double at = x + 124;
		at += word("filter", "All", at, top + 17, filter == null, () -> filter(null));
		for (Category c : Category.values()) at += word("filter", label(c), at, top + 17, filter == c, () -> filter(c));

		List<Category> groups = query.isEmpty() ? filter == null ? List.of(Category.values()) : List.of(filter) : new ArrayList<>();
		if (!query.isEmpty()) groups.add(null);
		// Headings only help when there is more than one kind on the page.
		int gap = 16, h = 20, head = groups.size() > 1 ? 18 : 0, from = top + 32, foot = 20;
		double column = (w - gap) / 2.0, content = 4;
		List<List<Module>> shown = new ArrayList<>();
		for (Category c : groups) {
			List<Module> in = Modules.ALL.stream().filter(m -> c == null ? (m.name + " " + m.description).toLowerCase(Locale.ROOT).contains(query) : m.category == c).toList();
			shown.add(in);
			content += head + (in.size() + 1) / 2 * h;
		}
		if (shown.getFirst().isEmpty()) Type.BODY.center("No mod is called \"" + Type.BODY.fit(query, 120) + "\". Try another word.", x, w, from + 40, Ui.MUTED);
		Module pointed = null;
		double y = list("mods", x - 4, from, w + 6, bottom - from - foot, content);
		for (int g = 0; g < groups.size(); g++) {
			if (head > 0 && y < bottom && y + head > from) Type.SMALL.draw(label(groups.get(g)), x, y + 11, Ui.MUTED);
			y += head;
			for (int i = 0; i < shown.get(g).size(); i++) {
				Module m = shown.get(g).get(i);
				double left = x + i % 2 * (column + gap), rowTop = y + i / 2 * h;
				if (rowTop < bottom && rowTop + h > from && row(m, left, rowTop, column, h)) pointed = m;
			}
			y += (shown.get(g).size() + 1) / 2 * h;
		}
		endList("mods", Ui.PANEL);
		long on = Modules.ALL.stream().filter(Module::enabled).count();
		Type.SMALL.draw(Type.SMALL.fit(pointed == null ? on + " on. Click a name for its settings." : pointed.description, w), x, bottom - foot / 2.0, Ui.MUTED);
	}

	/** A name and a switch. Says whether the mouse is on it. */
	private boolean row(Module m, double x, double y, double w, double h) {
		boolean over = area(x - 4, y, w + 8, h, () -> open(m));
		float hover = ease("row" + m.id, over), on = ease("on" + m.id, m.enabled());
		if (hover > 0) Ui.round(x - 4, y, w + 8, h, 6, Ui.clear(Ui.CARD, hover));
		String key = m.key == Module.NO_KEY ? "" : SimpleClient.keyName(m.key);
		double keyWidth = key.isEmpty() ? 0 : Type.SMALL.width(key) + 6;
		Type.BODY.draw(Type.BODY.fit(m.name, w - 30 - keyWidth), x, y + h / 2, Ui.mix(Ui.MUTED, Ui.TEXT, Math.max(on, hover)));
		if (!key.isEmpty()) Type.SMALL.right(key, x + w - 27, y + h / 2, Ui.MUTED);
		area(x + w - 25, y, 29, h, () -> m.setEnabled(!m.enabled()));
		toggle("switch" + m.id, x + w - 21, y + h / 2 - 6, m.enabled());
		return over;
	}

	private void filter(Category c) {
		filter = c;
		field("search", 32).setText("");
		toTop("mods");
	}

	private void open(Module m) {
		picked = m;
		bindingKey = false;
		stopTyping();
		toTop("settings");
		jump("page", 0);
	}

	private void back() {
		picked = null;
		bindingKey = false;
		stopTyping();
		jump("page", 0);
	}

	/** One mod: what it looks like if it can be drawn here, and everything you can change about it. */
	private void settings(Module m) {
		int x = px + PAD, w = pw - PAD * 2;
		iconButton("back", x, top + 9, 16, this::back);
		Type.TITLE.draw(Type.TITLE.fit(m.name, w - 60), x + 24, top + 17, Ui.TEXT);
		area(x + w - 25, top + 6, 29, 22, () -> m.setEnabled(!m.enabled()));
		toggle("switch" + m.id, x + w - 21, top + 11, m.enabled());
		double y = top + 36;
		for (String text : Type.SMALL.wrap(m.description, w, 2)) {
			Type.SMALL.draw(text, x, y, Ui.MUTED);
			y += 10;
		}
		String chat = chatSample(m);
		if (m instanceof HudModule || chat != null || m == Modules.CROSSHAIR) {
			Ui.round(x, y, w, 58, 8, Ui.SIDE);
			sample(m, chat, x, y, w, 58);
			y += 62;
		}
		int from = (int) y;
		double content = ROW * 2 + 8;
		for (Setting<?> s : m.settings) content += height(s, w);
		double at = list("settings", x, from, w, bottom - from - 2, content);
		line(x, at, m.holdKey ? "Hold key" : m.press != null ? "Key" : "Toggle key");
		button(bindingKey ? "Press a key" : SimpleClient.keyName(m.key), null, x + w - 80, at + 3, 80, 16, bindingKey, () -> bindingKey = !bindingKey);
		at += ROW;
		for (Setting<?> s : m.settings) {
			setting(m, s, x, at, w);
			at += height(s, w);
		}
		line(x, at, "Defaults");
		button("Reset", null, x + w - 80, at + 3, 80, 16, false, () -> {
			boolean was = m.enabled();
			m.reset();
			m.setEnabled(was);
			stopTyping();
		});
		endList("settings", Ui.PANEL);
	}

	/** A label over a hairline, so settings read as one list. */
	private void line(double x, double y, String label) {
		Ui.round(x, y, px + pw - PAD - x, 1 / Ui.unit(), 0, Ui.LINE);
		Type.BODY.draw(label, x, y + ROW / 2.0, Ui.TEXT);
	}

	/** Settings put their label on the left half and their control on the right. */
	private double height(Setting<?> s, double w) {
		return s instanceof Setting.Choice c && !Colors.isColor(c) ? 4 + 18 * chips(c, 0, 0, w * 0.62, false) : ROW;
	}

	private void setting(Module m, Setting<?> s, double x, double y, double w) {
		String key = m.id + s.name;
		line(x, y, s.name);
		double half = w * 0.5, left = x + w - half;
		switch (s) {
			case Setting.Bool b -> {
				area(x, y, w, ROW, () -> b.set(!b.get()));
				toggle("set" + key, x + w - 21, y + 5, b.get());
			}
			case Setting.Choice c -> {
				if (!Colors.isColor(c)) {
					chips(c, x + w, y + 3, w * 0.62, true);
					return;
				}
				double sx = x + w - c.options.size() * 16 + 1;
				for (String option : c.options) {
					boolean hover = area(sx - 1, y + 3, 15, 16, () -> c.set(option));
					swatch(sx, y + 5.5, 11, Colors.of(option), Ui.PANEL, option.equals(c.get()), hover);
					sx += 16;
				}
			}
			case Setting.Num n -> {
				double share = (n.get() - n.min) / (n.max - n.min), room = half - 32;
				boolean hover = area(left - 3, y, room + 6, ROW, () -> slider = () -> n.set(n.min + Math.clamp((mx - left - 5) / (room - 10), 0.0, 1.0) * (n.max - n.min)));
				double knob = left + 5 + (room - 10) * ease("num" + key, (float) share), size = 9 + 2 * ease("knob" + key, hover), middle = y + ROW / 2.0;
				Ui.round(left, middle - 1.5, room, 3, 1.5, Ui.LINE);
				Ui.round(left, middle - 1.5, knob - left, 3, 1.5, Ui.ACCENT, Ui.ROSE);
				Ui.round(knob - size / 2, middle - size / 2, size, size, size / 2, 0xFFFFFFFF);
				Type.BODY.right(n.step >= 1 ? String.valueOf(n.get().intValue()) : String.format(Locale.ROOT, "%.1f", n.get()), x + w, middle, Ui.MUTED);
			}
			case Setting.Text t -> {
				TextFieldWidget f = field(t, Setting.Text.MAX);
				if (f.isFocused()) t.set(f.getText());
				else if (!f.getText().equals(t.get())) f.setText(t.get());
				input(f, null, "Click to type", left, y + 2, half, 18);
			}
		}
	}

	/** Lays the options out in rows that end at {@code right}, and says how many rows that took. */
	private int chips(Setting.Choice c, double right, double y, double w, boolean draw) {
		List<List<String>> rows = new ArrayList<>(List.of(new ArrayList<>()));
		double used = 0;
		for (String option : c.options) {
			double wide = Type.BODY.width(option) + 16;
			if (used > 0 && used + wide > w) {
				rows.add(new ArrayList<>());
				used = 0;
			}
			rows.getLast().add(option);
			used += wide + 2;
		}
		if (draw) for (int i = 0; i < rows.size(); i++) {
			double at = right;
			for (String option : rows.get(i)) at -= Type.BODY.width(option) + 18;
			for (String option : rows.get(i)) at += chip(c, option, at + 2, y + i * 18, 16, option.equals(c.get()), () -> c.set(option)) + 2;
		}
		return rows.size();
	}

	/** A line this mod would put in chat, or null. */
	private String chatSample(Module m) {
		String you = minecraft.getSession().getUsername();
		if (m == Modules.KILL_SAY) return "<" + you + "> " + Modules.KILL_LINES.get().split("\\|")[0].strip().replace("{victim}", "Steve");
		if (m == Modules.AUTO_GG) return "<" + you + "> " + Modules.GG_MESSAGE.get();
		if (m == Modules.NAME_PING) return "<Steve> hi " + you + "!";
		if (m == Modules.CHAT_TIME) return "\u00a77[18:42]\u00a7r <Steve> hi";
		if (m == Modules.HIGHLIGHT) return "\u00a7e\u00a7l> \u00a7r<Steve> anyone up for a duel?";
		if (m == Modules.CHAT_FACES) return "<" + you + "> " + ChatTools.faces(":shrug: :heart: :star:");
		if (m == Modules.STACK_CHAT) return "<Steve> hi \u00a77(x3)";
		return null;
	}

	/** The real HUD element, chat line or crosshair. */
	private void sample(Module m, String chat, double x, double y, double w, double h) {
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
		} else {
			GlStateManager.pushMatrix();
			GlStateManager.translated(x + w / 2, y + h / 2, 0);
			GlStateManager.scaled(2, 2, 1);
			SimpleClient.crosshair(0, 0);
			GlStateManager.popMatrix();
		}
	}

	/** Whole pixels keep Minecraft's font sharp. */
	private static double sharp(double fit) {
		double whole = Math.floor(fit * Ui.unit()) / Ui.unit();
		return whole > 0 ? whole : fit;
	}

	private void profiles() {
		int x = px + PAD, w = split - px - PAD * 2;
		TextFieldWidget name = field("profile", 32);
		input(name, null, "New profile name", x, top + 8, w - 52, 18);
		button("Create", null, x + w - 48, top + 8, 48, 18, true, () -> run(() -> {
			SimpleClient.profiles.switchTo(name.getText().strip());
			name.setText("");
		}, "Created"));
		List<String> names;
		try {
			names = SimpleClient.profiles.names();
		} catch (IOException e) {
			names = List.of(SimpleClient.profiles.active());
		}
		int from = top + 34;
		double y = list("profiles", x - 4, from, w + 6, bottom - from - 4, names.size() * ROW + 4);
		for (String each : names) {
			boolean on = each.equals(SimpleClient.profiles.active());
			float hover = ease("profile" + each, area(x - 4, y, w + 8, ROW, () -> run(() -> SimpleClient.profiles.switchTo(each), "Switched to " + each)));
			if (hover > 0) Ui.round(x - 4, y, w + 8, ROW, 6, Ui.clear(Ui.CARD, hover));
			Type.BODY.draw(Type.BODY.fit(each, w - 40), x, y + ROW / 2.0, on ? Ui.TEXT : Ui.mix(Ui.MUTED, Ui.TEXT, hover));
			if (on) Type.SMALL.right("In use", x + w, y + ROW / 2.0, Ui.ACCENT);
			y += ROW;
		}
		endList("profiles", Ui.PANEL);

		int rx = split, rw = px + pw - PAD - split, ry = top + 8;
		Type.BODY.draw("Menu color", rx, ry + 9, Ui.TEXT);
		double step = (rw - 14) / (Ui.THEMES.length - 1.0);
		for (int i = 0; i < Ui.THEMES.length; i++) {
			double sx = rx + i * step, sy = ry + 24;
			String id = String.valueOf(i);
			swatch(sx, sy, 14, Ui.THEMES[i][1], Ui.PANEL, Ui.THEMES[i][0] == Ui.ACCENT, area(sx - 2, sy - 2, 18, 18, () -> SimpleClient.profiles.cosmetics.put("theme", id)));
			Ui.round(sx, sy, 14, 14, 7, Ui.THEMES[i][0], Ui.THEMES[i][1]);
		}
		line(rx, ry + 50, "Share this profile");
		button("Copy", null, rx, ry + 74, (rw - 6) / 2.0, 18, false, () -> {
			setClipboard(SimpleClient.profiles.export());
			notice = "Copied " + SimpleClient.profiles.active();
		});
		button("Paste", null, rx + (rw + 6) / 2.0, ry + 74, (rw - 6) / 2.0, 18, false, () -> run(() -> {
			SimpleClient.profiles.importJson(getClipboard());
			SimpleClient.profiles.save();
		}, "Pasted into " + SimpleClient.profiles.active()));
		paragraph(notice.isEmpty() ? "Copy puts every setting and cosmetic on your clipboard as text. Paste replaces the ones in this profile." : notice, rx, ry + 104, rw, notice.isEmpty() ? Ui.MUTED : Ui.ACCENT);
	}

	static void paragraph(String words, double x, double y, double w, int color) {
		for (String text : Type.SMALL.wrap(words, w, 5)) {
			Type.SMALL.draw(text, x, y, color);
			y += 10;
		}
	}

	@Override
	public void tick() {
		super.tick();
		// PNGs dropped into the folder show up on their own.
		if (page.equals("Skin") && ticks++ % 20 == 0) Skins.reload();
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
			if (typing == field("search", 32)) {
				toTop("mods");
				if (typing.getText().equalsIgnoreCase("meow") && minecraft.player != null) {
					minecraft.player.playSound("mob.cat.meow", 1, 1);
					lol.realcat.simpleclient.fx.Party.confetti(minecraft.player.x, minecraft.player.y + 1.5, minecraft.player.z);
				}
			}
		} else if (key == Keyboard.KEY_ESCAPE && picked != null) {
			back();
		} else if (key == Keyboard.KEY_ESCAPE || key == SimpleClient.MENU_KEY) {
			minecraft.openScreen(parent);
		} else if (page.equals("Mods") && picked == null && chr > ' ') {
			TextFieldWidget search = field("search", 32);
			search.setFocused(true);
			search.keyPressed(chr, key);
			toTop("mods");
		}
	}
}
