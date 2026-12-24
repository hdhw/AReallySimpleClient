package lol.realcat.simpleclient.cosmetics;

import lol.realcat.simpleclient.Modules;
import lol.realcat.simpleclient.cosmetics.Cosmetics.Slot;
import lol.realcat.simpleclient.ui.Type;
import lol.realcat.simpleclient.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;
import net.minecraft.util.math.MathHelper;

/** Walks your pet after you. The mob is never added to the world, so it can't be hit, block anything or reach a server. */
public final class PetFollower {
	private static MobEntity pet;
	private static Cosmetic kind;
	private static int still;
	private static boolean walking;
	private static final long TALK_MS = 3500;
	private static final String[] ANY = {"hi", "where are we going?", "carry me", "nice hat", "did you eat today?", "i saw a bug", "you're doing great", "are we there yet?", "zzz", "wait for me!"},
			CAT = {"meow", "mrrp", "feed me", "prrr", "i knocked it over", "mew?", "that box is mine", ":3"}, CHEER = {"nice one!", "gg", "again! again!", "you scratched them!", "wow"};
	private static String words;
	private static long said, next;

	private PetFollower() {}

	public static void tick(Minecraft mc) {
		Cosmetic want = Cosmetics.worn(Slot.PET);
		if (pet == null || want != kind || pet.world != mc.world) {
			kind = want;
			pet = want instanceof Cosmetic.Pet p ? p.spawn().apply(mc.world) : null;
			if (pet == null) return;
			pet.setSilent(true);
			teleport(mc);
		}
		var player = mc.player;
		double dx = player.x + sideX(mc) - pet.x, dy = player.y - pet.y, dz = player.z + sideZ(mc) - pet.z;
		double distance = Math.hypot(dx, dz);
		if (distance > 14 || Math.abs(dy) > 8) {
			teleport(mc);
			return;
		}
		remember();
		// Start late and stop early, so the pet doesn't shuffle every time you turn your head.
		walking = distance > (walking ? 0.4 : 2);
		still = walking ? 0 : still + 1;
		double speed = walking ? Math.min(Math.max(distance * 0.16, 0.12), 0.7) : 0;
		boolean airborne = dy > 1.6 && !player.onGround;
		if (airborne) pet.velocityY = dy * 0.12;
		else if (pet.onGround) pet.velocityY = pet.collidingHorizontally && speed > 0 ? 0.42 : -0.08;
		else pet.velocityY = (pet.velocityY - 0.08) * 0.98;
		double fromX = pet.x, fromZ = pet.z;
		pet.move(distance > 0 ? dx / distance * speed : 0, pet.velocityY, distance > 0 ? dz / distance * speed : 0);

		float stride = (float) Math.min(Math.hypot(pet.x - fromX, pet.z - fromZ) * 4, 1);
		pet.walkAnimationSpeed += (stride - pet.walkAnimationSpeed) * 0.4f;
		pet.walkAnimationProgress += pet.walkAnimationSpeed;
		float look = angle(player.x - pet.x, player.z - pet.z);
		if (speed > 0) pet.bodyYaw += MathHelper.wrapDegrees(angle(dx, dz) - pet.bodyYaw) * 0.35f;
		pet.headYaw = pet.bodyYaw + Math.clamp(MathHelper.wrapDegrees(look - pet.bodyYaw), -60f, 60f);
		pet.yaw = pet.bodyYaw;
		if (pet instanceof TameableEntity t) t.setSitting(still > 50);
		pet.ticks++;
		long now = System.currentTimeMillis();
		if (next == 0) next = now + 8000;
		if (now > next) {
			String[] lines = Math.random() < 0.6 && kind.id().contains("cat") ? CAT : ANY;
			say(lines[(int) (Math.random() * lines.length)]);
		}
	}

	/** The pet's spot: a block and a half to your right, slightly behind. */
	private static double sideX(Minecraft mc) {
		return Math.sin(Math.toRadians(mc.player.bodyYaw - 65)) * 1.5;
	}

	private static double sideZ(Minecraft mc) {
		return -Math.cos(Math.toRadians(mc.player.bodyYaw - 65)) * 1.5;
	}

	private static float angle(double dx, double dz) {
		return (float) Math.toDegrees(Math.atan2(dz, dx)) - 90;
	}

	private static void teleport(Minecraft mc) {
		pet.setPositionAndAngles(mc.player.x, mc.player.y, mc.player.z, mc.player.bodyYaw, 0);
		pet.move(sideX(mc), 0, sideZ(mc));
		pet.bodyYaw = pet.headYaw = mc.player.bodyYaw;
		pet.velocityY = 0;
		remember();
	}

	private static void say(String line) {
		words = line;
		said = System.currentTimeMillis();
		// Somewhere between 25 seconds and a minute and a half until the next one.
		next = said + 25_000 + (long) (Math.random() * 65_000);
	}

	/** You won a fight. */
	public static void cheer() {
		if (pet != null) say(CHEER[(int) (Math.random() * CHEER.length)]);
	}

	/** What the pet is saying, or null when it's quiet. */
	public static String words() {
		return pet == null || System.currentTimeMillis() - said > TALK_MS ? null : words;
	}

	/** Whether the pet has a bubble or a name over it. */
	public static boolean talks() {
		return pet != null && (Modules.PET_TALK.enabled() && words() != null || Modules.PET_NAME.enabled() && !Modules.PET_NAME_TEXT.get().isBlank());
	}

	/** Draws the speech bubble, or the pet's name while it's quiet. */
	public static void speech(float t) {
		String line = Modules.PET_TALK.enabled() ? words() : null;
		if (line == null) {
			name(Modules.PET_NAME_TEXT.get().strip(), t);
			return;
		}
		double p = (System.currentTimeMillis() - said) / (double) TALK_MS, in = Math.min(1, p * 16), out = Math.min(1, (1 - p) * 12), size = (1 - Math.pow(1 - in, 3)) * out;
		if (size < 0.02) return;
		GlStateManager.pushMatrix();
		double tall = kind instanceof Cosmetic.Pet k && k.flies() ? 1.75 : Math.max(pet.height, 0.7) + 0.35;
		lol.realcat.simpleclient.fx.WorldFx.billboard(mid(pet.prevX, pet.x, t), mid(pet.prevY, pet.y, t) + tall, mid(pet.prevZ, pet.z, t), 0.016 * size);
		double w = Type.STRONG.width(line) + 14;
		Ui.round(-w / 2, -16, w, 16, 8, 0xF0FFFFFF, 0xF0FFF0EA);
		Ui.round(-3, -1, 5, 5, 2.5, 0xF0FFF0EA, 0xF0FFF0EA);
		Type.STRONG.center(line, -w / 2, w, -8, 0xFF2A2230);
		GlStateManager.popMatrix();
	}

	private static void name(String name, float t) {
		double w = Type.STRONG.width(name) + 12, tall = kind instanceof Cosmetic.Pet k && k.flies() ? 1.75 : Math.max(pet.height, 0.7) + 0.35;
		GlStateManager.pushMatrix();
		lol.realcat.simpleclient.fx.WorldFx.billboard(mid(pet.prevX, pet.x, t), mid(pet.prevY, pet.y, t) + tall, mid(pet.prevZ, pet.z, t), 0.014);
		Ui.round(-w / 2, -14, w, 14, 7, 0xA01A1524, 0xA01A1524);
		Type.STRONG.center(name, -w / 2, w, -7, 0xFFFFFFFF);
		GlStateManager.popMatrix();
	}

	private static void remember() {
		pet.lastX = pet.prevX = pet.x;
		pet.lastY = pet.prevY = pet.y;
		pet.lastZ = pet.prevZ = pet.z;
		pet.lastYaw = pet.yaw;
		pet.lastBodyYaw = pet.bodyYaw;
		pet.lastHeadYaw = pet.headYaw;
		pet.lastWalkAnimationSpeed = pet.walkAnimationSpeed;
	}

	public static void render(float tickDelta) {
		Minecraft mc = Minecraft.getInstance();
		if (pet == null || pet.world != mc.world) return;
		EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
		// The block-breaking overlay leaves its doubling blend on, which would blow out the pet's colours.
		GlStateManager.disableBlend();
		GlStateManager.blendFunc(770, 771);
		mc.gameRenderer.enableLightMap();
		Shape shape = ((Cosmetic.Pet) kind).shape();
		if (shape == null) dispatcher.render(pet, tickDelta);
		else render(shape, dispatcher, mc.getCamera(), tickDelta);
		mc.gameRenderer.disableLightMap();
	}

	private static void render(Shape shape, EntityRenderDispatcher dispatcher, Entity camera, float t) {
		double x = mid(pet.prevX, pet.x, t) - mid(camera.prevX, camera.x, t), y = mid(pet.prevY, pet.y, t) - mid(camera.prevY, camera.y, t), z = mid(pet.prevZ, pet.z, t) - mid(camera.prevZ, camera.z, t);
		int light = pet.getLightLevel(t);
		GLX.multiTexCoord2f(GLX.GL_TEXTURE1, light & 0xFFFF, light >>> 16);
		GlStateManager.enableRescaleNormal();
		GlStateManager.pushMatrix();
		GlStateManager.translated(x, y + (((Cosmetic.Pet) kind).flies() ? 0.75 : 0), z);
		GlStateManager.rotatef(180 - pet.lastBodyYaw - MathHelper.wrapDegrees(pet.bodyYaw - pet.lastBodyYaw) * t, 0, 1, 0);
		GlStateManager.scalef(-1, -1, 1);
		shape.draw(new Shape.Motion(Shape.Motion.clock(), Math.min(pet.lastWalkAnimationSpeed + (pet.walkAnimationSpeed - pet.lastWalkAnimationSpeed) * t, 1), 0, 0, light));
		GlStateManager.popMatrix();
		GlStateManager.disableRescaleNormal();
		// Only the shadow: the animal underneath stays hidden.
		dispatcher.getRenderer(pet).postRender(pet, x, y, z, 0, t);
	}

	private static double mid(double a, double b, float t) {
		return a + (b - a) * t;
	}
}
