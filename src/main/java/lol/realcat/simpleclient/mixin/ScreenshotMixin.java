package lol.realcat.simpleclient.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import java.awt.image.BufferedImage;
import lol.realcat.simpleclient.Desktop;
import lol.realcat.simpleclient.Modules;
import net.minecraft.client.Screenshot;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Screenshot.class)
abstract class ScreenshotMixin {
	@Inject(method = "take(Ljava/io/File;Ljava/lang/String;IILnet/minecraft/client/render/pipeline/RenderTarget;)Lnet/minecraft/text/Text;", at = @At(value = "INVOKE", target = "Ljavax/imageio/ImageIO;write(Ljava/awt/image/RenderedImage;Ljava/lang/String;Ljava/io/File;)Z", remap = false))
	private static void simpleclient$copy(CallbackInfoReturnable<Text> cir, @Local BufferedImage image) {
		if (Modules.COPY_SHOT.enabled()) Desktop.copy(image);
	}
}
