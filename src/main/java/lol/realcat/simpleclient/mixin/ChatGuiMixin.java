package lol.realcat.simpleclient.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import lol.realcat.simpleclient.Modules;
import net.minecraft.client.gui.chat.ChatGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChatGui.class)
abstract class ChatGuiMixin {
	@ModifyExpressionValue(method = "addMessage(Lnet/minecraft/text/Text;IIZ)V", at = @At(value = "CONSTANT", args = "intValue=100"))
	private int simpleclient$history(int lines) {
		return Modules.LONG_CHAT.enabled() ? 2000 : lines;
	}
}
