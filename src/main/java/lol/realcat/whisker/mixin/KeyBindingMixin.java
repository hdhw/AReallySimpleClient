package lol.realcat.whisker.mixin;

import lol.realcat.whisker.*;
import com.llamalad7.mixinextras.injector.*;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.*;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

import net.minecraft.client.options.KeyBinding;

@Mixin(KeyBinding.class)
abstract class KeyBindingMixin {
	@Inject(method = "click", at = @At("HEAD"))
	private static void whisker$click(int keyCode, CallbackInfo ci) {
		Whisker.onKey(keyCode);
	}

	@ModifyReturnValue(method = "isPressed", at = @At("RETURN"))
	private boolean whisker$toggle(boolean pressed) {
		return Whisker.isPressed((KeyBinding) (Object) this, pressed);
	}
}
