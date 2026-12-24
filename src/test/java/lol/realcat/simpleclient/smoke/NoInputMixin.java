package lol.realcat.simpleclient.smoke;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Ignores the real mouse and keyboard, so clicking in the test window can't change what is being tested. */
@Mixin({Minecraft.class, Screen.class})
abstract class NoInputMixin {
	@Redirect(method = "*", at = @At(value = "INVOKE", target = "Lorg/lwjgl/input/Mouse;next()Z", remap = false))
	private boolean smoke$noMouse() {
		return false;
	}

	@Redirect(method = "*", at = @At(value = "INVOKE", target = "Lorg/lwjgl/input/Keyboard;next()Z", remap = false))
	private boolean smoke$noKeys() {
		return false;
	}
}
