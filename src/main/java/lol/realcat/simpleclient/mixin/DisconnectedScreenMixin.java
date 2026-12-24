package lol.realcat.simpleclient.mixin;

import lol.realcat.simpleclient.Modules;
import lol.realcat.simpleclient.SimpleClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.menu.multiplayer.DisconnectedScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisconnectedScreen.class)
abstract class DisconnectedScreenMixin extends Screen {
	@Shadow @Final private Screen parent;

	@Inject(method = "init", at = @At("TAIL"))
	private void simpleclient$button(CallbackInfo ci) {
		if (Modules.RECONNECT.enabled() && SimpleClient.lastServer != null) buttons.add(new ButtonWidget(90, width / 2 - 100, buttons.getFirst().y + 24, "Reconnect"));
	}

	@Inject(method = "buttonClicked", at = @At("HEAD"))
	private void simpleclient$click(ButtonWidget button, CallbackInfo ci) {
		if (button.id == 90) minecraft.openScreen(new ConnectScreen(parent, minecraft, SimpleClient.lastServer));
	}
}
