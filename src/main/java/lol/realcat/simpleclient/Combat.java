package lol.realcat.simpleclient;

import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;

/** Reach, combo and kill tracking, and what they set off. It only reads what the game already did; it never changes a hit. */
public final class Combat {
	private static final long SHOW_MS = 3000, FIGHT_MS = 15_000, MARK_MS = 250;
	static int kills, streak, deaths;
	private static boolean dead;
	private static double reach;
	private static int combo;
	private static long lastHit;
	private static LivingEntity target;
	private static String lastKill;
	private static long lastKillAt;

	private Combat() {}

	public static void onAttack(Entity hit) {
		var mc = Minecraft.getInstance();
		if (hit instanceof LivingEntity living) {
			target = living;
			if (Modules.HIT_PARTICLES.enabled()) for (int i = 0; i < Modules.PARTICLE_AMOUNT.get(); i++) mc.particleManager.addEmitter(hit, particle(Modules.PARTICLE_KIND.get()));
		}
		if (Modules.HIT_SOUND.enabled()) {
			String sound = switch (Modules.SOUND_KIND.get()) { case "Pop" -> "random.pop"; case "Meow" -> "mob.cat.meow"; case "Pling" -> "note.pling"; case "Anvil" -> "random.anvil_land"; default -> "random.successful_hit"; };
			mc.player.playSound(sound, Modules.SOUND_VOLUME.get().floatValue() / 100, Modules.SOUND_PITCH.get().floatValue());
		}
		if (mc.crosshairTarget == null || mc.crosshairTarget.entity != hit) return;
		reach = mc.crosshairTarget.facePos.distanceTo(mc.player.getEyePosition(1));
		if (hit instanceof LivingEntity living && living.invulnerableTicks <= 10) combo++;
		lastHit = System.currentTimeMillis();
	}

	/** The server says something died. */
	public static void onDeath(Entity dead) {
		if (dead == target && dead != Minecraft.getInstance().player) killed(dead.getName());
	}

	/** Called for the death itself and for the chat line about it, whichever the server sends, so the second one is ignored. */
	static void killed(String victim) {
		long now = System.currentTimeMillis();
		if (victim.equals(lastKill) && now - lastKillAt < 3000) return;
		boolean known = fighting(victim);
		if (known && !(target instanceof PlayerEntity) && !Modules.KILL_MOBS.get()) {
			effect(target);
			target = null;
			return;
		}
		lastKill = victim;
		lastKillAt = now;
		kills++;
		streak++;
		AutoChat.onKill(victim);
		lol.realcat.simpleclient.cosmetics.PetFollower.cheer();
		if (known) effect(target);
		target = null;
	}

	static boolean fighting(String name) {
		return target != null && target.getName().equals(name);
	}

	private static void effect(LivingEntity at) {
		if (!Modules.KILL_EFFECT.enabled()) return;
		var mc = Minecraft.getInstance();
		if (Modules.KILL_KIND.get().equals("Lightning")) {
			mc.world.addGlobalEntity(new LightningBoltEntity(mc.world, at.x, at.y, at.z));
			return;
		}
		ParticleType kind = particle(Modules.KILL_KIND.get());
		for (int i = 0; i < 60; i++) {
			double a = i * 2.4, up = i / 60.0;
			mc.world.addParticle(kind, at.x + Math.cos(a) * 0.4, at.y + 0.3 + up * 1.6, at.z + Math.sin(a) * 0.4, Math.cos(a) * 0.18, 0.08 + up * 0.15, Math.sin(a) * 0.18);
		}
	}

	private static ParticleType particle(String name) {
		return switch (name) {
			case "Hearts" -> ParticleType.HEART;
			case "Flames" -> ParticleType.FLAME;
			case "Sparks" -> ParticleType.FIREWORKS_SPARK;
			case "Magic" -> ParticleType.CRIT_MAGIC;
			default -> ParticleType.CRIT;
		};
	}

	/** How visible the hit marker is, from 0 to 1. */
	static float mark() {
		return Math.max(0, 1 - (System.currentTimeMillis() - lastHit) / (float) MARK_MS);
	}

	static void tick(Minecraft mc) {
		boolean justHurt = mc.player.damagedTime > 0 && mc.player.damagedTimer == mc.player.damagedTime;
		if (justHurt || !recent()) combo = 0;
		if (dead != mc.player.getHealth() <= 0) {
			dead = !dead;
			if (dead) {
				deaths++;
				streak = 0;
			}
		}
		if (target != null && (target.world != mc.world || System.currentTimeMillis() - lastHit > FIGHT_MS)) target = null;
	}

	private static boolean recent() {
		return System.currentTimeMillis() - lastHit < SHOW_MS;
	}

	static List<String> reachText() {
		return recent() ? List.of(String.format(Locale.ROOT, "%.2f blocks", reach)) : List.of();
	}

	static List<String> comboText() {
		return combo > 1 ? List.of(combo + " combo") : List.of();
	}
}
