package lol.realcat.simpleclient.mixin;

import java.util.concurrent.ThreadLocalRandom;
import lol.realcat.simpleclient.Modules;
import net.minecraft.client.ParticleManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleManager.class)
abstract class ParticleManagerMixin {
	@Inject(method = "add", at = @At("HEAD"), cancellable = true)
	private void simpleclient$fewer(CallbackInfo ci) {
		if (Modules.FEWER_PARTICLES.enabled() && ThreadLocalRandom.current().nextInt(100) >= Modules.PARTICLE_SHARE.get()) ci.cancel();
	}
}
