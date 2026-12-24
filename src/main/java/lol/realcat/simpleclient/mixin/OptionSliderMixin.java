package lol.realcat.simpleclient.mixin;

import lol.realcat.simpleclient.ui.Ui;
import net.minecraft.client.gui.widget.OptionSliderWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Swaps the grey handle on the options sliders for a round one. It is drawn in two halves, so the second one is skipped. */
@Mixin(OptionSliderWidget.class)
abstract class OptionSliderMixin {
	@Redirect(method = "renderBackground", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/widget/OptionSliderWidget;drawTexture(IIIIII)V", ordinal = 0))
	private void simpleclient$handle(OptionSliderWidget slider, int x, int y, int u, int v, int w, int h) {
		Ui.round(x + 1, y + 3, 6, 14, 3, Ui.ACCENT, Ui.ROSE);
	}

	@Redirect(method = "renderBackground", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/widget/OptionSliderWidget;drawTexture(IIIIII)V", ordinal = 1))
	private void simpleclient$otherHalf(OptionSliderWidget slider, int x, int y, int u, int v, int w, int h) {}
}
