package lol.realcat.simpleclient.mixin;

import lol.realcat.simpleclient.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.layer.AbstractArmorLayer;
import net.minecraft.entity.living.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractArmorLayer.class)
abstract class ArmorLayerMixin {
	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void simpleclient$hide(LivingEntity who, float walk, float walkSpeed, float tickDelta, float bob, float yaw, float pitch, float scale, CallbackInfo ci) {
		if (Modules.HIDE_ARMOR.enabled() && who == Minecraft.getInstance().player) ci.cancel();
	}
}
