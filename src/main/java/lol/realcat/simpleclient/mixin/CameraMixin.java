package lol.realcat.simpleclient.mixin;

import lol.realcat.simpleclient.*;
import com.llamalad7.mixinextras.injector.*;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.*;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

import net.minecraft.client.render.Camera;
import net.minecraft.entity.living.player.PlayerEntity;

@Mixin(Camera.class)
abstract class CameraMixin {
	@Inject(method = "setup", at = @At("HEAD"))
	private static void simpleclient$freelookStart(PlayerEntity camera, boolean thirdPerson, CallbackInfo ci) {
		View.begin(camera);
	}

	@Inject(method = "setup", at = @At("RETURN"))
	private static void simpleclient$freelookEnd(PlayerEntity camera, boolean thirdPerson, CallbackInfo ci) {
		View.end(camera);
	}
}
