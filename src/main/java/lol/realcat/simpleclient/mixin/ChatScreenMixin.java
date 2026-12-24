package lol.realcat.simpleclient.mixin;

import lol.realcat.simpleclient.ChatTools;
import lol.realcat.simpleclient.Modules;
import lol.realcat.simpleclient.Toasts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.game.ChatScreen;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatScreen.class)
abstract class ChatScreenMixin {
	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void simpleclient$copy(int mouseX, int mouseY, int button, CallbackInfo ci) {
		if (button != 1 || !Modules.COPY_CHAT.enabled()) return;
		var chat = Minecraft.getInstance().gui.getChat();
		ChatTools.pointed = null;
		chat.getMessageAt(Mouse.getX(), Mouse.getY());
		if (ChatTools.pointed == null) return;
		Screen.setClipboard(ChatTools.whole(ChatTools.pointed, ((ChatGuiAccess) chat).simpleclient$messages()));
		Toasts.show("Message copied");
		ci.cancel();
	}
}
