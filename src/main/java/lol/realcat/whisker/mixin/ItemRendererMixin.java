package lol.realcat.whisker.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import lol.realcat.whisker.Colors;
import lol.realcat.whisker.Modules;
import net.minecraft.client.render.entity.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemRenderer.class)
abstract class ItemRendererMixin {
	@ModifyExpressionValue(method = "renderEnchantmentGlint", at = @At(value = "CONSTANT", args = "intValue=-8372020"))
	private int whisker$glint(int purple) {
		return Modules.GLINT.enabled() ? 0xFF000000 | Colors.of(Modules.GLINT_COLOR.get()) : purple;
	}
}
