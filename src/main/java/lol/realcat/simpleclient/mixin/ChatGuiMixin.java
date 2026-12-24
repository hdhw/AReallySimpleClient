package lol.realcat.simpleclient.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import lol.realcat.simpleclient.ChatTools;
import lol.realcat.simpleclient.Modules;
import net.minecraft.client.gui.ChatMessage;
import net.minecraft.client.gui.chat.ChatGui;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatGui.class)
abstract class ChatGuiMixin {
	@ModifyExpressionValue(method = "addMessage(Lnet/minecraft/text/Text;IIZ)V", at = @At(value = "CONSTANT", args = "intValue=100"))
	private int simpleclient$history(int lines) {
		return Modules.LONG_CHAT.enabled() ? 2000 : lines;
	}

	@Unique private long simpleclient$arrived;

	@Inject(method = "addMessage(Lnet/minecraft/text/Text;IIZ)V", at = @At("HEAD"))
	private void simpleclient$new(Text message, int id, int time, boolean rebuilding, CallbackInfo ci) {
		if (!rebuilding) simpleclient$arrived = System.currentTimeMillis();
	}

	@ModifyArg(method = "render", index = 1, at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/render/platform/GlStateManager;translatef(FFF)V"))
	private float simpleclient$slide(float y) {
		double left = 1 - (System.currentTimeMillis() - simpleclient$arrived) / 160.0;
		return Modules.SMOOTH_CHAT.enabled() && left > 0 ? y + (float) (9 * left * left) : y;
	}

	@ModifyArg(method = "render", index = 4, at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/gui/chat/ChatGui;fill(IIIII)V"))
	private int simpleclient$dark(int color) {
		// The game draws it at half strength, so 50% is what you're used to.
		return Modules.CHAT_BACK.enabled() ? (int) Math.min(255, (color >>> 24) * Modules.CHAT_DARK.get() / 50) << 24 : color;
	}

	@Inject(method = "getMessageAt", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/ChatMessage;getText()Lnet/minecraft/text/Text;"))
	private void simpleclient$point(int x, int y, CallbackInfoReturnable<Text> cir, @Local ChatMessage line) {
		ChatTools.pointed = line;
	}
}
