package lol.realcat.whisker.mixin;

import lol.realcat.whisker.cosmetics.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.entity.layer.CapeLayer;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(CapeLayer.class)
abstract class CapeLayerMixin {
	@Inject(method = "render(Lnet/minecraft/client/entity/living/player/ClientPlayerEntity;FFFFFFF)V", at = @At("HEAD"), cancellable = true)
	private void whisker$cape(ClientPlayerEntity player, float walk, float walkSpeed, float tickDelta, float bob, float yaw, float pitch, float scale, CallbackInfo ci) {
		if (player != Minecraft.getInstance().player || player.isInvisible() || !(Cosmetics.worn(Cosmetics.Slot.CAPE) instanceof Cosmetic.Cape cape)) return;
		CapeCloth.draw(cape, player, tickDelta);
		ci.cancel();
	}
}
