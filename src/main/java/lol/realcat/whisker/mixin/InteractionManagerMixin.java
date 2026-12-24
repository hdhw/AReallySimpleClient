package lol.realcat.whisker.mixin;

import lol.realcat.whisker.*;
import com.llamalad7.mixinextras.injector.*;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.*;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

import net.minecraft.entity.living.player.PlayerEntity;

@Mixin(ClientPlayerInteractionManager.class)
abstract class InteractionManagerMixin {
	@Inject(method = "attackEntity", at = @At("HEAD"))
	private void whisker$attack(PlayerEntity player, Entity target, CallbackInfo ci) {
		Combat.onAttack(target);
	}
}
