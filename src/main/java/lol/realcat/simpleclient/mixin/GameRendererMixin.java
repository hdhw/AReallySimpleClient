package lol.realcat.simpleclient.mixin;

import com.llamalad7.mixinextras.injector.*;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import lol.realcat.simpleclient.*;
import lol.realcat.simpleclient.Stats;
import lol.realcat.simpleclient.fx.*;
import net.minecraft.client.*;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;


@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
	@Shadow private Minecraft minecraft;

	@Inject(method = "render(FJ)V", at = @At("HEAD"))
	private void simpleclient$frame(float tickDelta, long start, CallbackInfo ci) {
		Stats.frame();
		View.update();
	}

	/** The last thing in the world, right before your hand is drawn on a fresh depth buffer. */
	@Inject(method = "render(IFJ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;clear(I)V", ordinal = 1))
	private void simpleclient$worldFx(int pass, float tickDelta, long limit, CallbackInfo ci) {
		WorldFx.render(tickDelta);
	}

	@Inject(method = "render(FJ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/GameRenderer;renderWorld(FJ)V", shift = At.Shift.AFTER))
	private void simpleclient$blur(float tickDelta, long start, CallbackInfo ci) {
		ScreenFx.blur(minecraft);
		ScreenFx.picture(minecraft);
	}

	@ModifyArg(method = {"setupCamera", "renderItemInHand", "render(IFJ)V", "renderClouds"}, index = 1, at = @At(value = "INVOKE", target = "Lorg/lwjgl/util/glu/Project;gluPerspective(FFFF)V", remap = false))
	private float simpleclient$stretch(float aspect) {
		return Modules.STRETCH.enabled() ? aspect / (1 + Modules.STRETCH_AMOUNT.get().floatValue() / 100) : aspect;
	}

	@Shadow private float fogRed;
	@Shadow private float fogGreen;
	@Shadow private float fogBlue;

	/** The painted skies have their own clouds. */
	@Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true)
	private void simpleclient$noClouds(CallbackInfo ci) {
		if (Sky.replaces(minecraft)) ci.cancel();
	}

	/** Far terrain fades into the painted sky instead of the game's own. */
	@Inject(method = "setupClearColor", at = @At("TAIL"))
	private void simpleclient$skyFog(float tickDelta, CallbackInfo ci) {
		int rgb = Sky.fog(minecraft);
		if (rgb == -1) return;
		fogRed = (rgb >> 16 & 255) / 255f;
		fogGreen = (rgb >> 8 & 255) / 255f;
		fogBlue = (rgb & 255) / 255f;
		GlStateManager.clearColor(fogRed, fogGreen, fogBlue, 0);
	}

	@Shadow private boolean thiccFog;

	@Inject(method = "setupFog", at = @At("TAIL"))
	private void simpleclient$noFog(int pass, float tickDelta, CallbackInfo ci) {
		// Pass -1 is the sky, which fades into the horizon with fog.
		if (pass < 0 || !Modules.NO_FOG.enabled() || thiccFog || minecraft.player == null || minecraft.player.hasStatusEffect(net.minecraft.entity.living.effect.StatusEffect.BLINDNESS)) return;
		if (net.minecraft.client.render.Camera.getBlockInside(minecraft.world, minecraft.getCamera(), tickDelta).getMaterial().isLiquid()) return;
		GlStateManager.fogStart(100_000);
		GlStateManager.fogEnd(200_000);
	}

	@ModifyExpressionValue(method = "tickFov", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/living/player/ClientPlayerEntity;getFovModifier()F"))
	private float simpleclient$steadyFov(float change) {
		return Modules.STEADY_FOV.enabled() ? 1 : change;
	}

	@ModifyReturnValue(method = "getFov", at = @At("RETURN"))
	private float simpleclient$zoom(float fov) {
		return fov / View.zoom();
	}

	@Redirect(method = "render(FJ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/living/player/LocalClientPlayerEntity;updateLocalPlayerCamera(FF)V"))
	private void simpleclient$turn(LocalClientPlayerEntity player, float dx, float dy) {
		dx /= View.zoom();
		dy /= View.zoom();
		if (!View.turn(dx, dy)) player.updateLocalPlayerCamera(dx, dy);
	}

	@Inject(method = "transformCamera", at = @At("HEAD"))
	private void simpleclient$freelookStart(float tickDelta, CallbackInfo ci) {
		View.begin(minecraft.getCamera());
	}

	@Inject(method = "transformCamera", at = @At("RETURN"))
	private void simpleclient$freelookEnd(float tickDelta, CallbackInfo ci) {
		View.end(minecraft.getCamera());
	}

	@ModifyExpressionValue(method = "updateLightMap", at = @At(value = "FIELD", target = "Lnet/minecraft/client/options/GameOptions;gamma:F"))
	private float simpleclient$fullbright(float gamma) {
		return Modules.FULLBRIGHT.enabled() ? 15 : gamma;
	}

	@ModifyExpressionValue(method = "applyHurtCam", at = @At(value = "CONSTANT", args = "floatValue=14.0"))
	private float simpleclient$hurtCam(float tilt) {
		return Modules.HURT_CAMERA.enabled() ? tilt * Modules.HURT_STRENGTH.get().floatValue() / 100 : tilt;
	}

	/** The hand has its own call to this, so it keeps bobbing. */
	@WrapWithCondition(method = "setupCamera", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/GameRenderer;applyViewBobbing(F)V"))
	private boolean simpleclient$steady(GameRenderer renderer, float tickDelta) {
		return !Modules.STEADY_CAMERA.enabled();
	}
}
