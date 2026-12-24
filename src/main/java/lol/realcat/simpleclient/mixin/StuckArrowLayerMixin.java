package lol.realcat.simpleclient.mixin;

import lol.realcat.simpleclient.Modules;
import net.minecraft.client.render.entity.layer.StuckArrowLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StuckArrowLayer.class)
abstract class StuckArrowLayerMixin {
	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void simpleclient$hide(CallbackInfo ci) {
		if (Modules.NO_ARROWS.enabled()) ci.cancel();
	}
}
