package lol.realcat.simpleclient;

import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;

/** A module that draws something movable on screen. */
public abstract class HudModule extends Module {
	private final double defaultX, defaultY;
	/** Position as a share of the free space, so elements stay on screen at any window size. */
	public double x, y;
	public final Setting.Num scale = add(new Setting.Num("Scale", 1, 0.5, 3, 0.1));
	public final Setting.Choice color = add(new Setting.Choice("Color", Colors.NAMES));
	public final Setting.Bool background = add(new Setting.Bool("Background", true));

	protected HudModule(String id, String name, String description, boolean enabled, double x, double y) {
		super(id, name, description, Category.HUD, enabled, NO_KEY);
		this.defaultX = this.x = x;
		this.defaultY = this.y = y;
	}

	public abstract int width();

	public abstract int height();

	/** Draws at 0,0. {@code preview} is true in the HUD editor, where there may be nothing to show yet. */
	protected abstract void draw(boolean preview);

	/** Runs 20 times a second in a world, so building text doesn't cost anything per frame. */
	public void tick(Minecraft mc) {}

	public boolean hasContent() {
		return true;
	}

	public int left(int screenWidth) {
		return (int) Math.round(x * Math.max(0, screenWidth - width() * scale.get()));
	}

	public int top(int screenHeight) {
		return (int) Math.round(y * Math.max(0, screenHeight - height() * scale.get()));
	}

	public void moveTo(double left, double top, int screenWidth, int screenHeight) {
		x = share(left, screenWidth - width() * scale.get());
		y = share(top, screenHeight - height() * scale.get());
	}

	static double share(double pos, double free) {
		return free <= 0 ? 0 : Math.clamp(pos / free, 0.0, 1.0);
	}

	public final void render(int screenWidth, int screenHeight, boolean preview) {
		if (!preview && !hasContent()) return;
		drawAt(left(screenWidth), top(screenHeight), scale.get(), preview);
	}

	/** Shows the element in the menu, even when it has nothing to say. */
	public final void sample(double left, double top, double size) {
		drawAt(left, top, size, true);
	}

	private void drawAt(double left, double top, double size, boolean preview) {
		GlStateManager.pushMatrix();
		GlStateManager.translated(left, top, 0);
		GlStateManager.scaled(size, size, 1);
		draw(preview);
		GlStateManager.popMatrix();
	}

	@Override
	public JsonObject save() {
		JsonObject o = super.save();
		o.addProperty("x", x);
		o.addProperty("y", y);
		return o;
	}

	@Override
	public void load(JsonObject o) {
		super.load(o);
		x = Math.clamp(number(o.get("x"), defaultX), 0.0, 1.0);
		y = Math.clamp(number(o.get("y"), defaultY), 0.0, 1.0);
	}
}
