package lol.realcat.simpleclient.mixin;

import lol.realcat.simpleclient.*;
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
	private void simpleclient$start(CallbackInfo ci) {
		SimpleClient.start((Minecraft) (Object) this);
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void simpleclient$tick(CallbackInfo ci) {
		SimpleClient.tick((Minecraft) (Object) this);
	}

	@Inject(method = "doAttack", at = @At("TAIL"))
	private void simpleclient$hitDelay(CallbackInfo ci) {
		if (Modules.HIT_DELAY.enabled() && attackCooldown == 10) attackCooldown = 0;
	}

	/** Menus are capped at 30 FPS in 1.8.9, which makes them feel laggy. */
	@ModifyExpressionValue(method = "getMaxFramerate", at = @At(value = "CONSTANT", args = "intValue=30"))
	private int simpleclient$menuFps(int cap) {
		return 144;
	}

	@ModifyReturnValue(method = "getMaxFramerate", at = @At("RETURN"))
	private int simpleclient$background(int fps) {
		return Modules.BACKGROUND.enabled() && !org.lwjgl.opengl.Display.isActive() ? Math.min(fps, 30) : fps;
	}
}
