package lol.realcat.whisker.mixin;

import lol.realcat.whisker.*;
import com.llamalad7.mixinextras.injector.*;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.client.*;
import net.minecraft.entity.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

import net.minecraft.client.render.entity.LivingEntityRenderer;

@Mixin(LivingEntityRenderer.class)
abstract class LivingEntityRendererMixin {
	private static final String SETUP = "setupOverlayColor(Lnet/minecraft/entity/living/LivingEntity;FZ)Z", PUT = "Ljava/nio/FloatBuffer;put(F)Ljava/nio/FloatBuffer;";

	@ModifyArg(method = SETUP, at = @At(value = "INVOKE", target = PUT, ordinal = 0, remap = false))
	private float whisker$red(float v) {
		return Modules.HIT_COLOR.enabled() ? (Colors.of(Modules.HURT_TINT.get()) >> 16 & 255) / 255f : v;
	}

	@ModifyArg(method = SETUP, at = @At(value = "INVOKE", target = PUT, ordinal = 1, remap = false))
	private float whisker$green(float v) {
		return Modules.HIT_COLOR.enabled() ? (Colors.of(Modules.HURT_TINT.get()) >> 8 & 255) / 255f : v;
	}

	@ModifyArg(method = SETUP, at = @At(value = "INVOKE", target = PUT, ordinal = 2, remap = false))
	private float whisker$blue(float v) {
		return Modules.HIT_COLOR.enabled() ? (Colors.of(Modules.HURT_TINT.get()) & 255) / 255f : v;
	}

	@ModifyArg(method = SETUP, at = @At(value = "INVOKE", target = PUT, ordinal = 3, remap = false))
	private float whisker$strength(float v) {
		return Modules.HIT_COLOR.enabled() ? Modules.HURT_TINT_STRENGTH.get().floatValue() / 100 : v;
	}
}
