package lol.realcat.simpleclient.ui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

/** A screen whose clickable areas are declared while drawing, so layout lives in one place. */
abstract class Panel extends Screen {
	private record Area(double x, double y, double w, double h, Runnable action) {}

	private static final class ScrollList {
		double x, y, w, h, content;
		float at;
		boolean shown;
	}

	private final List<Area> areas = new ArrayList<>();
	private final Map<Object, Float> eased = new HashMap<>();
	private double clipTop = 0, clipBottom = Integer.MAX_VALUE;
	private long last = System.nanoTime();
	private float step;
	protected final Screen parent;
	protected int mx, my;
	private final Map<String, ScrollList> lists = new HashMap<>();
	private final Map<Object, TextFieldWidget> fields = new HashMap<>();

	protected Panel(Screen parent) {
		this.parent = parent;
	}

	protected abstract void draw();

	/** Real pixels per unit, or 0 to follow the game's GUI scale. */
	protected float scale() {
		return 0;
	}

	@Override
	public void init(Minecraft minecraft, int width, int height) {
		this.minecraft = minecraft;
		float s = scale();
		super.init(minecraft, s == 0 ? width : (int) Math.ceil(minecraft.width / s), s == 0 ? height : (int) Math.ceil(minecraft.height / s));
	}

	@Override
	public final void render(int mouseX, int mouseY, float tickDelta) {
		long now = System.nanoTime();
		step = (float) (1 - Math.exp((last - now) / 3.5e7));
		last = now;
		mx = mouseX;
		my = mouseY;
		areas.clear();
		for (ScrollList l : lists.values()) l.shown = false;
		Ui.theme();
		float s = scale();
		if (s == 0) {
			draw();
			return;
		}
		mx = Mouse.getX() * width / minecraft.width;
		my = height - Mouse.getY() * height / minecraft.height - 1;
		float k = s / new Window(minecraft).getScale();
		Ui.menuScale(s);
		GlStateManager.pushMatrix();
		GlStateManager.scalef(k, k, 1);
		try {
			draw();
		} finally {
			GlStateManager.popMatrix();
			Ui.menuScale(0);
			Ui.alpha = 1;
		}
	}

	/** Slides towards {@code target} in about a tenth of a second. Starts there the first time. */
	protected float ease(Object key, float target) {
		return eased.merge(key, target, (at, to) -> Math.abs(to - at) < 0.002f ? to : at + (to - at) * step);
	}

	protected float ease(Object key, boolean on) {
		return ease(key, on ? 1f : 0f);
	}

	/** Puts an eased value somewhere at once. */
	protected void jump(Object key, float value) {
		eased.put(key, value);
	}

	/** Makes an area clickable and says whether the mouse is over it. */
	protected boolean area(double x, double y, double w, double h, Runnable action) {
		double top = Math.max(y, clipTop), bottom = Math.min(y + h, clipBottom);
		if (bottom <= top) return false;
		areas.add(new Area(x, top, w, bottom - top, action));
		return Ui.inside(mx, my, x, top, w, bottom - top);
	}

	protected void button(String label, String icon, double x, double y, double w, double h, boolean primary, Runnable action) {
		boolean over = area(x, y, w, h, action);
		float hover = ease("button" + label + (int) x, over ? Mouse.isButtonDown(0) ? 0.4f : 1 : 0);
		if (primary) Ui.round(x, y, w, h, 7, Ui.mix(Ui.ACCENT, 0xFFFFD2B5, hover), Ui.mix(Ui.ROSE, 0xFFFFB3BF, hover));
		else Ui.outlined(x, y, w, h, 7, Ui.mix(Ui.CARD, Ui.CARD_HOVER, hover), Ui.mix(Ui.LINE, Ui.MUTED, hover * 0.5f));
		int ink = primary ? Ui.ON_ACCENT : Ui.TEXT;
		String text = Type.BODY.fit(label, w - (icon == null ? 12 : 26));
		double left = x + (w - Type.BODY.width(text) - (icon == null ? 0 : 14)) / 2;
		if (icon != null) Icon.draw(icon, left, y + h / 2 - 5, 10, ink);
		Type.BODY.draw(text, icon == null ? left : left + 14, y + h / 2, ink);
	}

	/** A round button with only a picture on it. */
	protected void iconButton(String icon, double x, double y, double size, Runnable action) {
		float hover = ease("icon" + icon + (int) x + "," + (int) y, area(x, y, size, size, action));
		Ui.round(x, y, size, size, size / 2, Ui.mix(Ui.CARD, Ui.LINE, hover));
		double p = size * 0.6;
		Icon.draw(icon, x + (size - p) / 2, y + (size - p) / 2, p, Ui.mix(Ui.MUTED, Ui.TEXT, hover));
	}

	protected void toggle(Object key, double x, double y, boolean on) {
		float t = ease(key, on);
		Ui.round(x, y, 21, 12, 6, Ui.mix(Ui.LINE, Ui.ACCENT, t), Ui.mix(Ui.LINE, Ui.ROSE, t));
		Ui.round(x + 2 + t * 9, y + 2, 8, 8, 4, Ui.mix(Ui.MUTED, 0xFFFFFFFF, t));
	}

	/** Limits drawing and clicks to a box until {@link #unclip}. */
	protected void clip(double x, double y, double w, double h) {
		float u = Ui.unit();
		clipTop = y;
		clipBottom = y + h;
		GL11.glEnable(GL11.GL_SCISSOR_TEST);
		GL11.glScissor(Math.round((float) x * u), minecraft.height - Math.round((float) (y + h) * u), Math.round((float) w * u), Math.round((float) h * u));
	}

	protected void unclip() {
		clipTop = 0;
		clipBottom = Integer.MAX_VALUE;
		GL11.glDisable(GL11.GL_SCISSOR_TEST);
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		if (button != 0) return;
		for (int i = areas.size() - 1; i >= 0; i--) {
			Area a = areas.get(i);
			if (!Ui.inside(mouseX, mouseY, a.x, a.y, a.w, a.h)) continue;
			new ButtonWidget(0, 0, 0, "").playClickSound(minecraft.getSoundManager());
			a.action.run();
			return;
		}
	}

	@Override
	public void handleMouse() {
		super.handleMouse();
		int wheel = Mouse.getEventDWheel();
		if (wheel != 0) wheel(wheel > 0 ? 1 : -1);
	}

	protected void wheel(int direction) {
		for (ScrollList l : lists.values()) if (l.shown && Ui.inside(mx, my, l.x, l.y, l.w, l.h)) l.at = (float) Math.clamp(l.at - direction * 44, 0, Math.max(0, l.content - l.h));
	}

	/** Starts a scrolling list {@code content} units tall and returns where it begins. Draw it, then call {@link #endList}. */
	protected double list(String key, double x, double y, double w, double h, double content) {
		ScrollList l = lists.computeIfAbsent(key, k -> new ScrollList());
		l.x = x;
		l.y = y;
		l.w = w;
		l.h = h;
		l.content = content;
		l.shown = true;
		l.at = (float) Math.clamp(l.at, 0, Math.max(0, content - h));
		clip(x, y, w, h);
		return y - ease("scroll" + key, l.at);
	}

	/** Softens where the list is cut off, and shows how far down you are. */
	protected void endList(String key, int background) {
		unclip();
		ScrollList l = lists.get(key);
		double at = ease("scroll" + key, l.at), most = l.content - l.h;
		if (at > 0.5) Ui.strip(l.x, l.y, l.w, 12, background, Ui.clear(background, 0));
		if (most - at > 0.5) Ui.strip(l.x, l.y + l.h - 14, l.w, 14, Ui.clear(background, 0), background);
		if (most <= 0) return;
		double size = Math.max(20, l.h * l.h / l.content);
		Ui.round(l.x + l.w + 2, l.y + (l.h - size) * at / most, 3, size, 1.5, Ui.LINE);
	}

	protected void toTop(String key) {
		if (lists.containsKey(key)) lists.get(key).at = 0;
		jump("scroll" + key, 0);
	}

	/** Holds the text, cursor and selection of an input. {@link #input} draws it. */
	protected TextFieldWidget field(Object key, int max) {
		return fields.computeIfAbsent(key, k -> {
			TextFieldWidget f = new TextFieldWidget(0, textRenderer, 0, 0, 100_000, 10);
			f.setMaxLength(max);
			return f;
		});
	}

	/** The input being typed in, or null. */
	protected TextFieldWidget typing() {
		for (TextFieldWidget f : fields.values()) if (f.isFocused()) return f;
		return null;
	}

	protected void stopTyping() {
		for (TextFieldWidget f : fields.values()) f.setFocused(false);
	}

	@Override
	public void tick() {
		for (TextFieldWidget f : fields.values()) f.tick();
	}

	protected void input(TextFieldWidget f, String icon, String hint, double x, double y, double w, double h) {
		double left = x + (icon == null ? 8 : 23), room = x + w - 7 - left;
		String all = f.getText();
		int cursor = f.isFocused() ? f.getCursor() : 0, from = 0;
		while (Type.BODY.width(all.substring(from, cursor)) > room) from++;
		String shown = Type.BODY.head(all.substring(from), room);
		int start = from;
		boolean hover = area(x, y, w, h, () -> {
			int n = 0;
			while (n < shown.length() && Type.BODY.width(shown.substring(0, n + 1)) < mx - left + 2) n++;
			f.setFocused(true);
			f.setCursor(start + n);
		});
		float focus = ease(f, f.isFocused() ? 1 : hover ? 0.3f : 0);
		Ui.outlined(x, y, w, h, 7, Ui.SIDE, Ui.mix(Ui.LINE, Ui.ACCENT, focus));
		if (icon != null) Icon.draw(icon, x + 8, y + h / 2 - 5, 10, Ui.MUTED);
		if (all.isEmpty()) Type.BODY.draw(Type.BODY.fit(hint, room), left, y + h / 2, Ui.MUTED);
		if (f.isFocused()) {
			int end = Math.clamp(f.getSelectionEnd() - from, 0, shown.length()), here = Math.min(cursor - from, shown.length());
			double a = left + Type.BODY.width(shown.substring(0, here)), b = left + Type.BODY.width(shown.substring(0, end));
			if (end != here) Ui.round(Math.min(a, b), y + h / 2 - 6, Math.abs(a - b), 12, 2, Ui.clear(Ui.ACCENT, 0.4));
			if (System.currentTimeMillis() % 1000 < 600) Ui.round(a, y + h / 2 - 5, 1, 10, 0, Ui.ACCENT);
		}
		Type.BODY.draw(shown, left, y + h / 2, Ui.TEXT);
	}

	/** One of a few choices, side by side. Returns its width. */
	protected double chip(Object key, String label, double x, double y, double h, boolean on, Runnable action) {
		double w = Type.BODY.width(label) + 16;
		float hover = ease("chip" + key + label, area(x, y, w, h, action)), t = ease("chipOn" + key + label, on);
		if (t > 0) Ui.round(x, y, w, h, h / 2, Ui.clear(Ui.ACCENT, t), Ui.clear(Ui.ROSE, t));
		if (t < 1) Ui.round(x, y, w, h, h / 2, Ui.clear(Ui.mix(Ui.CARD, Ui.LINE, hover), 1 - t));
		Type.BODY.draw(label, x + 8, y + h / 2, Ui.mix(Ui.mix(Ui.MUTED, Ui.TEXT, hover), Ui.ON_ACCENT, t));
		return w;
	}

	/** A choice that is only a word. Returns how far the next one is. */
	protected double word(Object key, String label, double x, double middle, boolean on, Runnable action) {
		double w = Type.BODY.width(label);
		float hover = ease("word" + key + label, area(x - 5, middle - 9, w + 10, 18, action)), t = ease("wordOn" + key + label, on);
		Type.BODY.draw(label, x, middle, Ui.mix(Ui.mix(Ui.MUTED, Ui.TEXT, hover), Ui.ACCENT, t));
		return w + 11;
	}

	protected void swatch(double x, double y, double size, int color, int behind, boolean picked, boolean hover) {
		if (picked || hover) {
			Ui.round(x - 2.5, y - 2.5, size + 5, size + 5, size, picked ? Ui.TEXT : Ui.MUTED);
			Ui.round(x - 1.2, y - 1.2, size + 2.4, size + 2.4, size, behind);
		}
		Ui.round(x, y, size, size, size, color);
	}

	@Override
	protected void keyPressed(char chr, int key) {
		if (key == Keyboard.KEY_ESCAPE) minecraft.openScreen(parent);
	}

	@Override
	public boolean shouldPauseGame() {
		return false;
	}
}
