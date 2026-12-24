package lol.realcat.whisker.ui;

import java.awt.Desktop;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import lol.realcat.whisker.Whisker;
import lol.realcat.whisker.cosmetics.Cosmetic;
import lol.realcat.whisker.cosmetics.CosmeticLayer;
import lol.realcat.whisker.cosmetics.Cosmetics;
import lol.realcat.whisker.cosmetics.Cosmetics.Slot;
import lol.realcat.whisker.cosmetics.Shape;
import lol.realcat.whisker.fx.Ragdoll;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import org.lwjgl.input.Mouse;

/** The cosmetics page: things to wear on the left, you wearing them on the right. */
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
		int x = menu.px + MenuScreen.PAD, w = menu.split - MenuScreen.GAP - menu.px - MenuScreen.PAD * 2 - 4, y = menu.top + MenuScreen.PAD;
		Slot[] slots = Slot.values();
		double tab = (w + 4) / (double) slots.length;
		Ui.round(x, y, w + 4, 36, 9, Ui.SIDE);
		Ui.round(x + 2 + menu.ease("slot", slot.ordinal()) * tab, y + 2, tab - 4, 32, 8, Ui.ACCENT, Ui.ROSE);
		for (Slot s : slots) {
			double left = x + s.ordinal() * tab;
			float hover = menu.ease("slot" + s, menu.area(left, y, tab, 36, () -> {
				slot = s;
				menu.toTop("items");
			})), on = menu.ease("slotOn" + s, s == slot);
			int ink = Ui.mix(Ui.mix(Ui.MUTED, Ui.TEXT, hover), Ui.ON_ACCENT, on);
			Icon.draw(s.name(), left + tab / 2 - 7, y + 5, 14, ink);
			Type.SMALL.center(label(s), left, tab, y + 27, ink);
			// A dot on every kind you're wearing something of.
			if (Cosmetics.worn(s) != null) Ui.round(left + tab / 2 + 9, y + 6, 4, 4, 2, Ui.mix(Ui.ACCENT, Ui.ON_ACCENT, on));
		}

		int from = y + 44, columns = Math.max(1, w / 76), gap = 6, h = 78;
		double card = (w - (columns - 1) * gap) / (double) columns;
		List<Cosmetic> items = Cosmetics.in(slot);
		int cells = items.size() + (slot == Slot.CAPE ? 1 : 0);
		double y0 = menu.list("items", x, from, w, menu.bottom - from - 1, (cells + columns - 1) / columns * (h + gap) + 4);
		Cosmetic worn = Cosmetics.worn(slot), pointed = null;
		for (int i = 0; i < cells; i++) {
			double left = x + i % columns * (card + gap), top = y0 + i / columns * (h + gap);
			if (i == items.size()) {
				float hover = menu.ease("own", menu.area(left, top, card, h, Wardrobe::openCapeFolder));
				Ui.outlined(left, top, card, h, 10, Ui.mix(Ui.PANEL, Ui.CARD, hover), Ui.LINE);
				Icon.draw("plus", left + card / 2 - 9, top + 22, 18, Ui.mix(Ui.MUTED, Ui.ACCENT, hover));
				Type.BODY.center("Your own", left, card, top + h - 11, Ui.mix(Ui.MUTED, Ui.TEXT, hover));
				continue;
			}
			Cosmetic c = items.get(i);
			boolean over = menu.area(left, top, card, h, () -> Cosmetics.toggle(slot, c));
			if (over) pointed = c;
			if (top > menu.bottom || top + h < from) continue;
			float hover = menu.ease("item" + c.id(), over), on = menu.ease("worn" + slot + c.id(), worn == c);
			Ui.outlined(left, top, card, h, 10, Ui.mix(Ui.mix(Ui.CARD, Ui.CARD_HOVER, hover), Ui.tint(Ui.CARD, 0.2), on), Ui.mix(Ui.mix(Ui.CARD, Ui.LINE, hover), Ui.ACCENT, on));
			icon(c, (int) (left + card / 2), (int) top + 33, 1.08f + hover * 0.12f, false);
			(on > 0.5f ? Type.STRONG : Type.BODY).center(Type.STRONG.fit(c.name(), card - 8), left, card, top + h - 11, Ui.mix(Ui.TEXT, Ui.ACCENT, on));
		}
		menu.endList("items", Ui.PANEL);
		stage(pointed == null ? worn : pointed, worn);
		if (thrown != null) Cosmetics.tryOn(slot, pointed == null ? worn : pointed, this::fly);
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

	/** You, in everything you wear plus whatever the mouse is over. */
	private void stage(Cosmetic shown, Cosmetic worn) {
		Minecraft mc = Minecraft.getInstance();
		int x = menu.split + 1, w = menu.px + menu.pw - menu.split - 2, middle = x + w / 2, floor = menu.bottom - 92;
		Ui.round(x, menu.top + 1, w, menu.bottom - menu.top - 2, MenuScreen.ROUND - 1, Ui.tint(Ui.CARD, 0.3), Ui.PANEL);
		menu.area(x, menu.top, w, floor + 14 - menu.top, () -> spinFrom = menu.mx);
		if (!Mouse.isButtonDown(0)) spinFrom = -1;
		if (spinFrom >= 0) {
			spin += (menu.mx - spinFrom) * 1.5f;
			spinFrom = menu.mx;
		}
		front = menu.ease("front", slot != Slot.CAPE && slot != Slot.WINGS && slot != Slot.TAIL);
		Type.TITLE.center(Type.TITLE.fit(shown == null ? "Nothing here yet" : shown.name(), w - 24), x, w, menu.top + 18, Ui.TEXT);
		if (mc.player != null) {
			Type.SMALL.center("Grab yourself and throw, or drag beside you to spin", x, w, menu.top + 33, Ui.MUTED);
			// Wide wings have to fit too.
			int size = (int) Math.min(w * 0.5, (floor - menu.top - 48) / 2.25);
			float turn = spin + front * 180;
			// A round floor to stand on.
			GlStateManager.pushMatrix();
			GlStateManager.translated(middle, floor, 0);
			GlStateManager.scaled(1, 0.28, 1);
			Ui.round(-size * 0.75, -size * 0.75, size * 1.5, size * 1.5, size * 0.75, Ui.clear(Ui.ACCENT, 0.16), Ui.clear(Ui.ROSE, 0.05));
			GlStateManager.popMatrix();
			// Pops back up on the stage after a flight.
			int now = Math.round(size * menu.ease("landed", 1));
			if (thrown == null) menu.area(middle - size * 0.35, floor - size * 1.9, size * 0.7, size * 1.9, () -> pickUp(middle, floor, size, turn));
			Cosmetics.tryOn(slot, shown, () -> {
				if (thrown == null) entity(mc.player, middle, floor, now, turn);
				if (Cosmetics.worn(Slot.PET) instanceof Cosmetic.Pet pet) pet(pet, middle + w * 3 / 10, floor + 8, size * 0.62f, turn + 20);
			});
		} else if (shown != null) {
			icon(shown, middle, (menu.top + floor) / 2, 2.4f, true);
			Type.SMALL.center("Join a world to see it on you", x, w, floor + 4, Ui.MUTED);
		} else Type.BODY.center("Pick something on the left", x, w, (menu.top + floor) / 2.0, Ui.MUTED);

		if (worn != null && worn.color() != -1) {
			int now = Cosmetics.colorOf(worn), n = Cosmetics.DYES.length + 1;
			double step = Math.min(21, (w - 24) / (double) n), left = middle - step * n / 2 + (step - 14) / 2;
			for (int i = 0; i < n; i++) {
				int rgb = i == 0 ? worn.color() : Cosmetics.DYES[i - 1];
				double sx = left + i * step, sy = menu.bottom - 62;
				menu.swatch(sx, sy, 14, 0xFF000000 | rgb, Ui.CARD, rgb == now, menu.area(sx - 2, sy - 2, step, 18, () -> Cosmetics.dye(worn, rgb)));
			}
		}
		double half = (w - 26) / 2.0;
		menu.button("Surprise me", "shuffle", x + 10, menu.bottom - 33, half, 23, true, Wardrobe::shuffle);
		menu.button("Take all off", null, x + 16 + half, menu.bottom - 33, half, 23, false, () -> {
			for (Slot s : Slot.values()) Whisker.profiles.cosmetics.remove(s.name());
			Whisker.save();
		});
	}

	private static void shuffle() {
		for (Slot s : Slot.values()) {
			List<Cosmetic> all = Cosmetics.in(s);
			Whisker.profiles.cosmetics.put(s.name(), all.get(ThreadLocalRandom.current().nextInt(all.size())).id());
		}
		Whisker.save();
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

	private static void openCapeFolder() {
		try {
			Desktop.getDesktop().open(Cosmetics.capeFolder().toFile());
		} catch (IOException | RuntimeException e) {
			Whisker.LOGGER.error("Couldn't open {}", Cosmetics.capeFolder(), e);
		}
	}
}
