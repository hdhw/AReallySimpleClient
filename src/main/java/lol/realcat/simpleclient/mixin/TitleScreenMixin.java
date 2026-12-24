package lol.realcat.simpleclient.mixin;

import java.util.List;
import lol.realcat.simpleclient.*;
import lol.realcat.simpleclient.cosmetics.*;
import lol.realcat.simpleclient.ui.*;
import com.llamalad7.mixinextras.injector.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

import net.minecraft.client.gui.screen.menu.TitleScreen;

@Mixin(TitleScreen.class)
abstract class TitleScreenMixin extends Screen {
	@Inject(method = "init", at = @At("TAIL"))
	private void simpleclient$buttons(CallbackInfo ci) {
		if (minecraft.isDemo()) return;
		buttons.clear();
		int x = Math.max(16, width / 12), y = height / 2 - 24;
		buttons.add(new ButtonWidget(1, x, y, 150, 20, "Singleplayer"));
		buttons.add(new ButtonWidget(2, x, y + 24, 150, 20, "Multiplayer"));
		buttons.add(new ButtonWidget(90, x, y + 48, 73, 20, "Features"));
		buttons.add(new ButtonWidget(91, x + 77, y + 48, 73, 20, "Cosmetics"));
		buttons.add(new ButtonWidget(0, x, y + 72, 73, 20, "Options"));
		buttons.add(new ButtonWidget(4, x + 77, y + 72, 73, 20, "Quit"));
	}

	@Inject(method = "buttonClicked", at = @At("HEAD"))
	private void simpleclient$click(ButtonWidget button, CallbackInfo ci) {
		if (button.id == 91) MenuScreen.showCosmetics();
		if (button.id == 90 || button.id == 91) minecraft.openScreen(new MenuScreen(this));
	}

	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void simpleclient$render(int mouseX, int mouseY, float tickDelta, CallbackInfo ci) {
		if (minecraft.isDemo()) return;
		TitleScene.draw(width, height);
		int x = Math.max(16, width / 12), y = height / 2 - 24;
		Type.LOGO.draw("AReallySimpleClient", x - 1, y - 20, Ui.TEXT);
		Type.SMALL.draw("Minecraft 1.8.9", 6, height - 8, 0xFFB9A9B8);
		String copyright = "Copyright Mojang AB. Do not distribute!";
		Type.SMALL.draw(copyright, width - Type.SMALL.width(copyright) - 6, height - 8, 0xFFB9A9B8);
		for (ButtonWidget b : buttons) b.render(minecraft, mouseX, mouseY);
		ci.cancel();
	}
}
