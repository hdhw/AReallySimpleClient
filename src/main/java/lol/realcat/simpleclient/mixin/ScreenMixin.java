package lol.realcat.simpleclient.mixin;

import lol.realcat.simpleclient.ChatTools;
import lol.realcat.simpleclient.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.game.inventory.InventoryMenuScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
abstract class ScreenMixin {
	@Inject(method = "renderBackground(I)V", at = @At("HEAD"), cancellable = true)
	private void simpleclient$clear(int offset, CallbackInfo ci) {
		if (Modules.CLEAR_INVENTORY.enabled() && (Object) this instanceof InventoryMenuScreen && Minecraft.getInstance().world != null) ci.cancel();
	}

	@ModifyVariable(method = "sendChatMessage(Ljava/lang/String;Z)V", at = @At("HEAD"), argsOnly = true)
	private String simpleclient$faces(String message) {
		return ChatTools.faces(message);
	}
}
