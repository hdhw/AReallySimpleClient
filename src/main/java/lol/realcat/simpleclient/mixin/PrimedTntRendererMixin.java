package lol.realcat.simpleclient.mixin;

import java.util.Locale;
import lol.realcat.simpleclient.Modules;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.PrimedTntRenderer;
import net.minecraft.entity.PrimedTntEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PrimedTntRenderer.class)
abstract class PrimedTntRendererMixin extends EntityRenderer<PrimedTntEntity> {
	private PrimedTntRendererMixin(EntityRenderDispatcher dispatcher) {
		super(dispatcher);
	}

	@Inject(method = "render(Lnet/minecraft/entity/PrimedTntEntity;DDDFF)V", at = @At("TAIL"))
	private void simpleclient$timer(PrimedTntEntity tnt, double x, double y, double z, float yaw, float tickDelta, CallbackInfo ci) {
		if (!Modules.TNT_TIMER.enabled()) return;
		float left = Math.max(0, tnt.fuseTimer - tickDelta) / 20;
		renderNameTag(tnt, (left > 2 ? "\u00a7a" : left > 1 ? "\u00a7e" : "\u00a7c") + String.format(Locale.ROOT, "%.1f", left), x, y, z, 64);
	}
}
