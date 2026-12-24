package lol.realcat.simpleclient.mixin;

import com.llamalad7.mixinextras.injector.*;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import lol.realcat.simpleclient.*;
import net.minecraft.client.*;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.*;
import net.minecraft.entity.living.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;


@Mixin(LivingEntityRenderer.class)
abstract class LivingEntityRendererMixin {
	private static final String SETUP = "setupOverlayColor(Lnet/minecraft/entity/living/LivingEntity;FZ)Z", PUT = "Ljava/nio/FloatBuffer;put(F)Ljava/nio/FloatBuffer;";

	@ModifyReturnValue(method = "shouldRenderNameTag(Lnet/minecraft/entity/living/LivingEntity;)Z", at = @At("RETURN"))
	private boolean simpleclient$ownName(boolean shown, LivingEntity entity) {
		Minecraft mc = Minecraft.getInstance();
		return shown || Modules.OWN_NAME.enabled() && entity == mc.player && mc.options.perspective != 0 && !lol.realcat.simpleclient.fx.Ragdoll.posing() && !entity.isInvisible() && Minecraft.isDisplayGui();
	}

	@ModifyArg(method = SETUP, at = @At(value = "INVOKE", target = PUT, ordinal = 0, remap = false))
	private float simpleclient$red(float v) {
		return Modules.HIT_COLOR.enabled() ? (Colors.of(Modules.HURT_TINT.get()) >> 16 & 255) / 255f : v;
	}

	@ModifyArg(method = SETUP, at = @At(value = "INVOKE", target = PUT, ordinal = 1, remap = false))
	private float simpleclient$green(float v) {
		return Modules.HIT_COLOR.enabled() ? (Colors.of(Modules.HURT_TINT.get()) >> 8 & 255) / 255f : v;
	}

	@ModifyArg(method = SETUP, at = @At(value = "INVOKE", target = PUT, ordinal = 2, remap = false))
	private float simpleclient$blue(float v) {
		return Modules.HIT_COLOR.enabled() ? (Colors.of(Modules.HURT_TINT.get()) & 255) / 255f : v;
	}

	@ModifyArg(method = SETUP, at = @At(value = "INVOKE", target = PUT, ordinal = 3, remap = false))
	private float simpleclient$strength(float v) {
		return Modules.HIT_COLOR.enabled() ? Modules.HURT_TINT_STRENGTH.get().floatValue() / 100 : v;
	}

	/** Sneaking players get their name tag from here. */
	@ModifyExpressionValue(method = "renderNameTag(Lnet/minecraft/entity/living/LivingEntity;DDD)V", at = @At(value = "CONSTANT", args = "floatValue=0.25"))
	private float simpleclient$box(float dark) {
		return Modules.CLEAN_NAMES.enabled() ? 0 : dark;
	}
}
