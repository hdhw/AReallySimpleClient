package lol.realcat.simpleclient.mixin;

import lol.realcat.simpleclient.*;
import com.llamalad7.mixinextras.injector.*;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.*;
import net.minecraft.entity.Entity;
import net.minecraft.client.render.platform.GlStateManager;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

import net.minecraft.client.render.ItemInHandRenderer;

@Mixin(ItemInHandRenderer.class)
abstract class ItemInHandRendererMixin {
	/** 1.8 passes 0 swing while blocking; 1.7 passed the real swing. Ordinal 2 is the sword-block case. */
	@ModifyArg(method = "renderInFirstPerson", index = 1, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/ItemInHandRenderer;applyFirstPersonTransform(FF)V", ordinal = 2))
	private float simpleclient$blockHit(float swing, @Local(argsOnly = true) float tickDelta) {
		return Modules.BLOCK_HIT.enabled() ? Minecraft.getInstance().player.getAttackAnimationProgress(tickDelta) : swing;
	}

	@Inject(method = {"applyFirstPersonTransform", "renderHand"}, at = @At("HEAD"))
	private void simpleclient$handPlace(CallbackInfo ci) {
		if (Modules.HAND_VIEW.enabled()) GlStateManager.translatef(Modules.HAND_X.get().floatValue() / 100, Modules.HAND_Y.get().floatValue() / 100, -Modules.HAND_Z.get().floatValue() / 100);
	}

	@Inject(method = "applyFirstPersonTransform", at = @At("TAIL"))
	private void simpleclient$handSize(CallbackInfo ci) {
		float size = Modules.HAND_VIEW.enabled() ? Modules.HAND_SIZE.get().floatValue() / 100 : 1;
		if (size != 1) GlStateManager.scalef(size, size, size);
	}

	@Inject(method = "renderOnFireEffect", at = @At("HEAD"))
	private void simpleclient$fireDown(float tickDelta, CallbackInfo ci) {
		GlStateManager.pushMatrix();
		if (Modules.LOW_FIRE.enabled()) GlStateManager.translatef(0, -0.006f * Modules.FIRE_DROP.get().floatValue(), 0);
	}

	@Inject(method = "renderOnFireEffect", at = @At("RETURN"))
	private void simpleclient$fireDone(float tickDelta, CallbackInfo ci) {
		GlStateManager.popMatrix();
	}
}
