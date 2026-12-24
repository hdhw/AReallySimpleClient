package lol.realcat.simpleclient.ui;

import java.awt.Desktop;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import lol.realcat.simpleclient.SimpleClient;
import lol.realcat.simpleclient.cosmetics.Cosmetic;
import lol.realcat.simpleclient.cosmetics.CosmeticLayer;
import lol.realcat.simpleclient.cosmetics.Cosmetics;
import lol.realcat.simpleclient.cosmetics.Cosmetics.Slot;
import lol.realcat.simpleclient.cosmetics.Shape;
import lol.realcat.simpleclient.fx.Ragdoll;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import org.lwjgl.input.Mouse;

/** The cosmetics page: things to wear on the left, you wearing them on the right. The skin page borrows its cards and stage. */
final class Wardrobe {
	private static Slot slot = Slot.CAPE;
	private static final Map<String, MobEntity> PET_ICONS = new HashMap<>();
	private static float spin = 200;
	/** 1 when the tab is about something you see from the front, so you turn around for it. */
	private static float front;
	private final MenuScreen menu;
	private int spinFrom = -1;
	/** You, once you've been picked up off the stage. */
	private Ragdoll thrown;
	private long thrownAt;
	private int thrownSize;

	Wardrobe(MenuScreen menu) {
		this.menu = menu;
	}

	private static String label(Slot s) {
		return switch (s) { case CAPE -> "Capes"; case HAT -> "Hats"; case FACE -> "Face"; case WINGS -> "Wings"; case TAIL -> "Tails"; case AURA -> "Auras"; case PET -> "Pets"; };
	}

	void draw() {
		int x = menu.px + MenuScreen.PAD, w = menu.split - menu.px - MenuScreen.PAD * 2, y = menu.top;
		Slot[] slots = Slot.values();
		double words = 0;
		for (Slot s : slots) words += Type.BODY.width(label(s)) + 11;
		double at = x, spare = Math.max(0, (w + 11 - words) / (slots.length - 1));
		for (Slot s : slots) {
			double left = at;
			at += menu.word("slot", label(s), left, y + 17, s == slot, () -> {
				slot = s;
				menu.toTop("items");
			}) + spare;
			// A dot on every kind you're wearing something of.
			if (Cosmetics.worn(s) != null) Ui.round(left + Type.BODY.width(label(s)) / 2 - 1.5, y + 25, 3, 3, 1.5, Ui.ACCENT);
		}

		int from = y + 34, columns = 4, gap = 4, h = 58;
		double card = (w - (columns - 1) * gap) / (double) columns;
		List<Cosmetic> items = Cosmetics.in(slot);
		int cells = items.size() + (slot == Slot.CAPE ? 1 : 0);
		double y0 = menu.list("items", x, from, w, menu.bottom - from - 4, (cells + columns - 1) / columns * (h + gap) + 4);
		Cosmetic worn = Cosmetics.worn(slot), pointed = null;
		for (int i = 0; i < cells; i++) {
			double left = x + i % columns * (card + gap), top = y0 + i / columns * (h + gap);
			if (i == items.size()) {
				card("own", "Your own", left, top, card, h, false, () -> openFolder(Cosmetics.capeFolder()));
				Icon.draw("plus", left + card / 2 - 7, top + 17, 14, Ui.MUTED);
				continue;
			}
			Cosmetic c = items.get(i);
			if (card("item" + slot + c.id(), c.name(), left, top, card, h, worn == c, () -> Cosmetics.toggle(slot, c))) pointed = c;
			if (top <= menu.bottom && top + h >= from) icon(c, (int) (left + card / 2), (int) top + 25, 0.8f + 0.08f * menu.ease("carditem" + slot + c.id(), pointed == c), false);
		}
		menu.endList("items", Ui.PANEL);
		Cosmetic shown = pointed == null ? worn : pointed;
		stage(shown == null ? "Nothing on" : shown.name(), slot != Slot.CAPE && slot != Slot.WINGS && slot != Slot.TAIL, draw -> Cosmetics.tryOn(slot, shown, draw));
		if (Minecraft.getInstance().player == null && shown != null) icon(shown, menu.split + (menu.px + menu.pw - menu.split) / 2, (menu.top + menu.bottom - 60) / 2, 1.8f, true);

		int rx = menu.split, rw = menu.px + menu.pw - MenuScreen.PAD - rx;
		if (worn != null && worn.color() != -1) {
			int now = Cosmetics.colorOf(worn), n = Cosmetics.DYES.length + 1;
			double step = rw / (double) n;
			for (int i = 0; i < n; i++) {
				int rgb = i == 0 ? worn.color() : Cosmetics.DYES[i - 1];
				double sx = rx + i * step + (step - 9) / 2, sy = menu.bottom - 44;
				menu.swatch(sx, sy, 9, 0xFF000000 | rgb, Ui.PANEL, rgb == now, menu.area(sx - 1.5, sy - 4, step, 17, () -> Cosmetics.dye(worn, rgb)));
			}
		}
		menu.button("Random", null, rx, menu.bottom - 28, (rw - 6) / 2.0, 18, true, Wardrobe::shuffle);
		menu.button("Clear all", null, rx + (rw + 6) / 2.0, menu.bottom - 28, (rw - 6) / 2.0, 18, false, () -> {
			for (Slot s : Slot.values()) SimpleClient.profiles.cosmetics.remove(s.name());
			SimpleClient.save();
		});
	}

	/** A place in the grid with a name under it. Says whether the mouse is on it. */
	boolean card(String key, String name, double x, double y, double w, double h, boolean on, Runnable action) {
		boolean over = menu.area(x, y, w, h, action);
		float hover = menu.ease("card" + key, over), chosen = menu.ease("cardOn" + key, on);
		if (chosen > 0) Ui.outlined(x, y, w, h, 8, Ui.clear(Ui.tint(Ui.CARD, 0.15), chosen), Ui.clear(Ui.ACCENT, chosen));
		else if (hover > 0) Ui.round(x, y, w, h, 8, Ui.clear(Ui.CARD, hover));
		Type.SMALL.center(Type.SMALL.fit(name, w - 6), x, w, y + h - 8, Ui.mix(Ui.mix(Ui.MUTED, Ui.TEXT, hover), Ui.ACCENT, chosen));
		return over;
	}

	/** Puts something on you while you are being drawn. */
	interface Dress {
		void on(Runnable draw);
	}

	private void pickUp(int middle, int floor, int size, float turn) {
		thrown = new Ragdoll(1);
		thrownSize = size;
		thrown.x = middle / (double) size;
		thrown.y = (menu.height - floor) / (double) size + Ragdoll.HALF;
		thrown.yaw = turn;
		thrownAt = System.nanoTime();
		thrown.grab();
	}

	/** Lets you tumble across the whole menu, bumping into the edges of the screen. */
	private void fly() {
		Ragdoll b = thrown;
		long now = System.nanoTime();
		double passed = (now - thrownAt) / 1e9, size = thrownSize, half = Ragdoll.HALF;
		thrownAt = now;
		if (b.state == Ragdoll.State.HELD) {
			// Held by the head, so the rest of you dangles.
			b.pull(menu.mx / size, (menu.height - menu.my) / size - 0.9, 0);
			if (!Mouse.isButtonDown(0)) b.letGo();
		}
		b.step(passed, (axis, by) -> switch (axis) {
			case 0 -> Math.clamp(b.x + by, half, Math.max(half, menu.width / size - half)) - b.x;
			case 1 -> Math.clamp(b.y + by, half, Math.max(half, menu.height / size - half)) - b.y;
			default -> 0;
		});
		double bump = b.bump();
		if (bump > 0) Minecraft.getInstance().player.playSound(bump > 11 ? "mob.slime.big" : "mob.slime.small", (float) Math.min(0.5, bump * 0.03), 1.3f);
		if (b.state == Ragdoll.State.STANDING) {
			thrown = null;
			menu.jump("landed", 0);
			return;
		}
		// Everything else on the page has been drawn, so you go on top of it.
		GlStateManager.clear(org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT);
		lit(b.x * size, menu.height - b.y * size, size, () -> b.draw(Minecraft.getInstance().player, 1));
		if (b.state == Ragdoll.State.FLYING) menu.area(b.x * size - size * 0.6, menu.height - (b.y + 0.9) * size, size * 1.2, size * 1.5, b::grab);
	}

	/** You on the right, in what you wear plus whatever the mouse is over. */
	void stage(String title, boolean forward, Dress dress) {
		Minecraft mc = Minecraft.getInstance();
		int x = menu.split - 6, w = menu.px + menu.pw - x - 1, middle = x + w / 2, floor = menu.bottom - 62;
		menu.area(x, menu.top, w, floor + 12 - menu.top, () -> spinFrom = menu.mx);
		if (!Mouse.isButtonDown(0)) spinFrom = -1;
		if (spinFrom >= 0) {
			spin += (menu.mx - spinFrom) * 1.5f;
			spinFrom = menu.mx;
		}
		front = menu.ease("front", forward);
		Type.STRONG.center(Type.STRONG.fit(title, w - 16), x, w, menu.top + 17, Ui.TEXT);
		if (mc.player == null) {
			Type.SMALL.center("Join a world to see it on you", x, w, floor + 4, Ui.MUTED);
			return;
		}
		// Wide wings have to fit too.
		int size = (int) Math.min(w * 0.4, (floor - menu.top - 26) / 2.25);
		float turn = spin + front * 180;
		// A round floor to stand on.
		GlStateManager.pushMatrix();
		GlStateManager.translated(middle, floor, 0);
		GlStateManager.scaled(1, 0.28, 1);
		Ui.round(-size * 0.75, -size * 0.75, size * 1.5, size * 1.5, size * 0.75, Ui.clear(Ui.ACCENT, 0.16), Ui.clear(Ui.ROSE, 0.05));
		GlStateManager.popMatrix();
		// Pops back up on the stage after a flight.
		int now = Math.round(size * menu.ease("landed", 1));
		if (thrown == null) {
			menu.area(middle - size * 0.35, floor - size * 1.9, size * 0.7, size * 1.9, () -> pickUp(middle, floor, size, turn));
			if (Ui.inside(menu.mx, menu.my, x, menu.top + 26, w, floor - menu.top - 26)) Type.SMALL.center("Throw yourself or drag to spin", x, w, floor + 12, Ui.MUTED);
		}
		dress.on(() -> {
			if (thrown == null) entity(mc.player, middle, floor, now, turn);
			if (Cosmetics.worn(Slot.PET) instanceof Cosmetic.Pet pet) pet(pet, middle + w * 3 / 10, floor + 6, size * 0.62f, turn + 20);
		});
		if (thrown != null) dress.on(this::fly);
	}

	private static void shuffle() {
		for (Slot s : Slot.values()) {
			List<Cosmetic> all = Cosmetics.in(s);
			SimpleClient.profiles.cosmetics.put(s.name(), all.get(ThreadLocalRandom.current().nextInt(all.size())).id());
		}
		SimpleClient.save();
	}

	static void icon(Cosmetic c, int x, int y, float zoom, boolean big) {
		Minecraft mc = Minecraft.getInstance();
		float turn = big ? spin + front * 180 : System.currentTimeMillis() % 9000 / 25f;
		switch (c) {
			case Cosmetic.Cape cape -> {
				var skin = cape.skin();
				int w = Math.round(28 * zoom), h = Math.round(44 * zoom);
				float across = (float) (w / (skin.right() - skin.left())), down = (float) (h / (skin.bottom() - skin.top()));
				GlStateManager.color4f(1, 1, 1, 1);
				mc.getTextureManager().bind(skin.texture());
				GuiElement.drawTexture(x - w / 2, y - h / 2, (float) (skin.left() * across), (float) (skin.top() * down), w, h, across, down);
			}
			case Cosmetic.Hat hat -> voxels(hat.shape(), x, y + Math.round(11 * zoom), 42 * zoom, turn + 180, false);
			// Face pieces are only a front, so they sway instead of turning their empty back to you.
			case Cosmetic.Face face -> voxels(face.shape(), x, y - Math.round(12 * zoom), 52 * zoom, big ? turn + 180 : (float) Math.sin(Math.toRadians(turn)) * 32, false);
			case Cosmetic.Aura aura -> voxels(aura.shape(), x, y + Math.round(16 * zoom), 14 * zoom, turn, false);
			case Cosmetic.Tail tail -> voxels(tail.shape(), x + Math.round(8 * zoom), y - Math.round(4 * zoom), (c.id().equals("bunny") ? 60 : 29) * zoom, big ? turn : 215 + (float) Math.sin(Math.toRadians(turn)) * 30, false);
			case Cosmetic.Wings wings -> voxels(wings.shape(), x, y, 19 * zoom, big ? turn : 180 + (float) Math.sin(Math.toRadians(turn)) * 25, true);
			case Cosmetic.Pet pet when pet.shape() == null && mc.world == null -> Type.SMALL.center("Join a world", x - 40, 80, y, Ui.MUTED);
			case Cosmetic.Pet pet -> pet(pet, x, y + Math.round(19 * zoom), 40 * zoom, turn);
		}
	}

	private static void pet(Cosmetic.Pet pet, int x, int y, float size, float turn) {
		if (pet.shape() != null) {
			voxels(pet.shape(), x, y, size, turn + 180, false);
			return;
		}
		var world = Minecraft.getInstance().world;
		MobEntity mob = PET_ICONS.compute(pet.id(), (id, old) -> old == null || old.world != world ? pet.spawn().apply(world) : old);
		entity(mob, x, y, Math.round(mob.isBaby() ? size : size * 0.75f), turn);
	}

	private static void voxels(Shape shape, int x, int y, float size, float turn, boolean pair) {
		GlStateManager.enableDepthTest();
		GlStateManager.enableRescaleNormal();
		GlStateManager.pushMatrix();
		GlStateManager.translatef(x, y, 100);
		GlStateManager.scalef(-size, size, size);
		// Models are upside down here, so flip while placing the light or it shines from below.
		GlStateManager.rotatef(180, 0, 0, 1);
		Lighting.turnOn();
		GlStateManager.rotatef(-180, 0, 0, 1);
		GlStateManager.rotatef(-18, 1, 0, 0);
		GlStateManager.rotatef(turn, 0, 1, 0);
		if (pair) CosmeticLayer.drawWings(shape, Shape.Motion.idle());
		else shape.draw(Shape.Motion.idle());
		GlStateManager.popMatrix();
		Lighting.turnOff();
		GlStateManager.disableRescaleNormal();
	}

	static void entity(LivingEntity e, int x, int y, int size, float turn) {
		lit(x, y, size, () -> Ragdoll.facing(e, turn, 1));
	}

	/** Sets up the light and a space where up is up and one block is {@code size} wide. */
	private static void lit(double x, double y, double size, Runnable draw) {
		GlStateManager.color4f(1, 1, 1, 1);
		GlStateManager.enableDepthTest();
		GlStateManager.enableColorMaterial();
		GlStateManager.pushMatrix();
		GlStateManager.translated(x, y, 100);
		GlStateManager.scaled(-size, size, size);
		GlStateManager.rotatef(180, 0, 0, 1);
		GlStateManager.rotatef(135, 0, 1, 0);
		Lighting.turnOn();
		GlStateManager.rotatef(-135, 0, 1, 0);
		Minecraft.getInstance().getEntityRenderDispatcher().setCameraYaw(180);
		draw.run();
		GlStateManager.popMatrix();
		Lighting.turnOff();
		GlStateManager.disableRescaleNormal();
		GlStateManager.activeTexture(org.lwjgl.opengl.GL13.GL_TEXTURE1);
		GlStateManager.disableTexture();
		GlStateManager.activeTexture(org.lwjgl.opengl.GL13.GL_TEXTURE0);
	}

	static void openFolder(Path folder) {
		try {
			Files.createDirectories(folder);
			Desktop.getDesktop().open(folder.toFile());
		} catch (IOException | RuntimeException e) {
			SimpleClient.LOGGER.error("Couldn't open {}", folder, e);
		}
	}
}
