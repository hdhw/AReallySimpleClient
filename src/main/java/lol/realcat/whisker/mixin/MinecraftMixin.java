package lol.realcat.whisker.mixin;

import lol.realcat.whisker.*;
import com.llamalad7.mixinextras.injector.*;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.*;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
	@Shadow private int attackCooldown;

	@Inject(method = "init", at = @At("TAIL"))
	private void whisker$start(CallbackInfo ci) {
		Whisker.start((Minecraft) (Object) this);
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void whisker$tick(CallbackInfo ci) {
		Whisker.tick((Minecraft) (Object) this);
	}

	@Inject(method = "doAttack", at = @At("TAIL"))
	private void whisker$hitDelay(CallbackInfo ci) {
		if (Modules.HIT_DELAY.enabled() && attackCooldown == 10) attackCooldown = 0;
	}

	/** Menus are capped at 30 FPS in 1.8.9, which makes them feel laggy. */
	@ModifyExpressionValue(method = "getMaxFramerate", at = @At(value = "CONSTANT", args = "intValue=30"))
	private int whisker$menuFps(int cap) {
		return 144;
	}

	@ModifyReturnValue(method = "getMaxFramerate", at = @At("RETURN"))
	private int whisker$background(int fps) {
		return Modules.BACKGROUND.enabled() && !org.lwjgl.opengl.Display.isActive() ? Math.min(fps, 30) : fps;
	}
}
