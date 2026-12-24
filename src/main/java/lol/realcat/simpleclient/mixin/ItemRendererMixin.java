package lol.realcat.simpleclient.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import lol.realcat.simpleclient.Colors;
import lol.realcat.simpleclient.Modules;
import net.minecraft.client.render.entity.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemRenderer.class)
abstract class ItemRendererMixin {
	@ModifyExpressionValue(method = "renderEnchantmentGlint", at = @At(value = "CONSTANT", args = "intValue=-8372020"))
	private int simpleclient$glint(int purple) {
		return Modules.GLINT.enabled() ? 0xFF000000 | Colors.of(Modules.GLINT_COLOR.get()) : purple;
	}
}
