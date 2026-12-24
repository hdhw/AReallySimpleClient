package lol.realcat.simpleclient.smoke;

import lol.realcat.simpleclient.Bench;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class SmokeMixin {
	@Inject(method = "tick", at = @At("TAIL"))
	private void smoke$tick(CallbackInfo ci) {
		Bench.tick((Minecraft) (Object) this);
	}

	@Inject(method = "runGame", at = @At("TAIL"))
	private void smoke$frame(CallbackInfo ci) {
		Bench.frame();
	}

	@Inject(method = "updateDisplay", at = @At("HEAD"))
	private void smoke$swapStart(CallbackInfo ci) {
		Bench.swap(true);
	}

	@Inject(method = "updateDisplay", at = @At("RETURN"))
	private void smoke$swapEnd(CallbackInfo ci) {
		Bench.swap(false);
	}

	/** The test must not steal the mouse from whoever is using the computer. */
	@Inject(method = "lockMouse", at = @At("HEAD"), cancellable = true)
	private void smoke$mouse(CallbackInfo ci) {
		ci.cancel();
	}
}
