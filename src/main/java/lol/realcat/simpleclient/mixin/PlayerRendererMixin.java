package lol.realcat.simpleclient.mixin;

import com.llamalad7.mixinextras.injector.*;
import java.util.List;
import lol.realcat.simpleclient.*;
import lol.realcat.simpleclient.Modules;
import lol.realcat.simpleclient.cosmetics.*;
import lol.realcat.simpleclient.fx.*;
import lol.realcat.simpleclient.ui.*;
import net.minecraft.client.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.entity.*;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;


@Mixin(PlayerRenderer.class)
abstract class PlayerRendererMixin extends LivingEntityRenderer<ClientPlayerEntity> {
	private PlayerRendererMixin(EntityRenderDispatcher dispatcher, Model model, float shadow) {
		super(dispatcher, model, shadow);
	}

	@Inject(method = "<init>(Lnet/minecraft/client/render/entity/EntityRenderDispatcher;Z)V", at = @At("TAIL"))
	private void simpleclient$layer(EntityRenderDispatcher dispatcher, boolean thinArms, CallbackInfo ci) {
		addLayer(new CosmeticLayer((PlayerRenderer) (Object) this));
	}

	@Inject(method = "applyRotation(Lnet/minecraft/client/entity/living/player/ClientPlayerEntity;FFF)V", at = @At("TAIL"))
	private void simpleclient$emotePlace(ClientPlayerEntity player, float bob, float yaw, float tickDelta, CallbackInfo ci) {
		Emotes.place(player);
		if (player != Minecraft.getInstance().player || !Modules.YOUR_SIZE.enabled() || !Modules.UPSIDE_DOWN.get()) return;
		GlStateManager.translatef(0, player.height + 0.1f, 0);
		GlStateManager.rotatef(180, 0, 0, 1);
	}

	@Inject(method = "applyScale(Lnet/minecraft/client/entity/living/player/ClientPlayerEntity;F)V", at = @At("TAIL"))
	private void simpleclient$size(ClientPlayerEntity player, float tickDelta, CallbackInfo ci) {
		Minecraft mc = Minecraft.getInstance();
		// Menus have a fixed room for you, so only the world shows it.
		if (player != mc.player || mc.screen != null || !Modules.YOUR_SIZE.enabled()) return;
		float size = Modules.BODY_SIZE.get().floatValue() / 100;
		GlStateManager.scalef(size, size, size);
	}
}
