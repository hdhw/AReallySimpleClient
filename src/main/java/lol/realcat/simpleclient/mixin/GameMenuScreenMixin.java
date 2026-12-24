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

import net.minecraft.client.gui.screen.menu.GameMenuScreen;

@Mixin(GameMenuScreen.class)
abstract class GameMenuScreenMixin extends Screen {
	@Inject(method = "init", at = @At("TAIL"))
	private void simpleclient$button(CallbackInfo ci) {
		buttons.add(new ButtonWidget(90, width / 2 - 100, height / 4 + 56, "Features and cosmetics"));
	}

	@Inject(method = "buttonClicked", at = @At("HEAD"))
	private void simpleclient$click(ButtonWidget button, CallbackInfo ci) {
		if (button.id == 90) minecraft.openScreen(new MenuScreen(this));
	}
}
