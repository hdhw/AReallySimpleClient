package lol.realcat.simpleclient.cosmetics;

import lol.realcat.simpleclient.cosmetics.Cosmetics.Slot;
import lol.realcat.simpleclient.fx.Ragdoll;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerRenderer;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.client.render.platform.GlStateManager;

/** Draws your hat, face piece, wings, tail and aura on your own player. */
public final class CosmeticLayer implements EntityRenderLayer<ClientPlayerEntity> {
	private static float air, lastTime;
	private static double beats;
	private final PlayerRenderer parent;

	public CosmeticLayer(PlayerRenderer parent) {
		this.parent = parent;
	}

	@Override
	public void render(ClientPlayerEntity player, float walk, float walkSpeed, float tickDelta, float bob, float yaw, float pitch, float scale) {
		if (player != Minecraft.getInstance().player || player.isInvisible()) return;
		Cosmetic hat = Cosmetics.worn(Slot.HAT), wings = Cosmetics.worn(Slot.WINGS), face = Cosmetics.worn(Slot.FACE), aura = Cosmetics.worn(Slot.AURA), tail = Cosmetics.worn(Slot.TAIL);
		boolean dizzy = Ragdoll.seesStars();
		if (hat == null && wings == null && face == null && aura == null && tail == null && !dizzy) return;
		float time = Shape.Motion.clock(), passed = Math.clamp(time - lastTime, 0, 2), speed = Math.min(walkSpeed, 1);
		lastTime = time;
		// Eased and added up step by step, so jumping or sprinting never makes the wings snap to a new position.
		air += ((!player.onGround && player.vehicle == null ? 1 : 0) - air) * Math.min(1, passed * 0.3f);
		beats += passed * (0.0125 + speed * 0.0125 + air * 0.045);
		var motion = new Shape.Motion(time, speed, air, beats, player.getLightLevel(tickDelta));
		boolean helmet = player.inventory.getArmor(3) != null;
		if (hat instanceof Cosmetic.Hat h) onHead(h.shape(), player, helmet ? -0.5625f : -0.5f, 0, motion);
		// A helmet is thicker than the face, so move out in front of it.
		if (face instanceof Cosmetic.Face f) onHead(f.shape(), player, -0.5f, helmet ? -0.04f : 0, motion);
		if (wings instanceof Cosmetic.Wings w) {
			GlStateManager.pushMatrix();
			if (player.isSneaking()) GlStateManager.translatef(0, 0.2f, 0);
			parent.getModel().body.transform(0.0625f);
			drawWings(w.shape(), motion);
			GlStateManager.popMatrix();
		}
		if (dizzy) onHead(Auras.dizzy(), player, -0.5f, 0, motion);
		if (tail instanceof Cosmetic.Tail l) {
			GlStateManager.pushMatrix();
			if (player.isSneaking()) GlStateManager.translatef(0, 0.2f, 0);
			parent.getModel().body.transform(0.0625f);
			GlStateManager.translatef(0, 0.64f, 0.11f);
			l.shape().draw(motion);
			GlStateManager.popMatrix();
		}
		if (aura instanceof Cosmetic.Aura a) {
			GlStateManager.pushMatrix();
			// The model's feet.
			GlStateManager.translatef(0, 1.5f, 0);
			a.shape().draw(motion);
			GlStateManager.popMatrix();
		}
	}

	private void onHead(Shape shape, ClientPlayerEntity player, float up, float forward, Shape.Motion motion) {
		GlStateManager.pushMatrix();
		if (player.isSneaking()) GlStateManager.translatef(0, 0.2f, 0);
		parent.getModel().head.transform(0.0625f);
		GlStateManager.translatef(0, up, forward);
		shape.draw(motion);
		GlStateManager.popMatrix();
	}

	public static void drawWings(Shape wing, Shape.Motion motion) {
		GlStateManager.disableCull();
		for (int side = -1; side <= 1; side += 2) {
			GlStateManager.pushMatrix();
			GlStateManager.translated(side * 0.06, 0.16, 0.17);
			GlStateManager.scalef(side, 1, 1);
			wing.draw(motion);
			GlStateManager.popMatrix();
		}
		GlStateManager.enableCull();
	}

	@Override
	public boolean colorsWhenDamaged() {
		return true;
	}
}
