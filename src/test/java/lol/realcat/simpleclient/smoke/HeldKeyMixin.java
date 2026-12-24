package lol.realcat.simpleclient.smoke;

import lol.realcat.simpleclient.Smoke;
import lol.realcat.simpleclient.SimpleClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lets the test hold a key without touching the real keyboard. */
@Pseudo // absent in the vanilla run
@Mixin(value = SimpleClient.class, remap = false)
abstract class HeldKeyMixin {
	@Inject(method = "isKeyDown", at = @At("HEAD"), cancellable = true)
	private static void smoke$held(int code, CallbackInfoReturnable<Boolean> cir) {
		if (code != 0 && code == Smoke.heldKey) cir.setReturnValue(true);
	}
}
