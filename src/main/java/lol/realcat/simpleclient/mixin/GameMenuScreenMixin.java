package lol.realcat.simpleclient.mixin;

import com.llamalad7.mixinextras.injector.*;
import java.util.List;
import lol.realcat.simpleclient.*;
import lol.realcat.simpleclient.Modules;
import lol.realcat.simpleclient.cosmetics.*;
import lol.realcat.simpleclient.ui.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.GameMenuScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;


@Mixin(GameMenuScreen.class)
abstract class GameMenuScreenMixin extends Screen {
	@Inject(method = "init", at = @At("TAIL"))
	private void simpleclient$button(CallbackInfo ci) {
		buttons.add(new ButtonWidget(90, width / 2 - 100, height / 4 + 56, "Features and cosmetics"));
	}

	@Unique private boolean simpleclient$sure;

	@Inject(method = "buttonClicked", at = @At("HEAD"), cancellable = true)
	private void simpleclient$click(ButtonWidget button, CallbackInfo ci) {
		if (button.id == 90) minecraft.openScreen(new MenuScreen(this));
		if (button.id == 1 && !simpleclient$sure && Modules.CONFIRM_LEAVE.enabled() && !minecraft.isSingleplayer()) {
			simpleclient$sure = true;
			button.message = "Click again to disconnect";
			ci.cancel();
		}
	}
}
