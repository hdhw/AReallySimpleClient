package lol.realcat.simpleclient;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;

/** Warns about gear that is about to break, and about sitting still for too long. */
final class Reminders {
	/** The four armor slots and your hand. True once you were told, until it's repaired or swapped. */
	private static final boolean[] WARNED = new boolean[5];
	private static long rested = System.currentTimeMillis();

	private Reminders() {}

	static void tick(Minecraft mc) {
		if (Modules.BREAK_WARNING.enabled()) for (int i = 0; i < WARNED.length; i++) {
			ItemStack s = i == 4 ? mc.player.inventory.getSelectedItem() : mc.player.inventory.getArmor(i);
			boolean low = s != null && s.isDamageable() && breaking(s.getDamage(), s.getMaxDamage(), Modules.BREAK_AT.get());
			if (low && !WARNED[i]) {
				Toasts.show(s.getHoverName() + " is about to break");
				mc.player.playSound("random.break", 0.6f, 0.8f);
			}
			WARNED[i] = low;
		}
		long now = System.currentTimeMillis();
		if (!Modules.BREAKS.enabled()) rested = now;
		else if (now - rested > Modules.BREAK_MINUTES.get() * 60_000) {
			rested = now;
			Toasts.show("Stretch a little, drink some water");
			mc.player.playSound("random.orb", 0.5f, 0.8f);
		}
	}

	static boolean breaking(int damage, int most, double percent) {
		return (most - damage) * 100.0 <= most * percent;
	}
}
