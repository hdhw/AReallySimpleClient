package lol.realcat.simpleclient.mixin;

import lol.realcat.simpleclient.cosmetics.Skins;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.resource.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerEntity.class)
abstract class ClientPlayerEntityMixin {
	@Inject(method = "getSkinTextureLocation()Lnet/minecraft/resource/Identifier;", at = @At("HEAD"), cancellable = true)
	private void simpleclient$skin(CallbackInfoReturnable<Identifier> cir) {
		var skin = Skins.on((ClientPlayerEntity) (Object) this);
		if (skin != null) cir.setReturnValue(skin.texture());
	}

	@Inject(method = "getModelType", at = @At("HEAD"), cancellable = true)
	private void simpleclient$arms(CallbackInfoReturnable<String> cir) {
		var skin = Skins.on((ClientPlayerEntity) (Object) this);
		if (skin != null) cir.setReturnValue(Skins.slim(skin) ? "slim" : "default");
	}
}
