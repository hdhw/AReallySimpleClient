package lol.realcat.whisker.mixin;

import java.util.List;
import lol.realcat.whisker.*;
import lol.realcat.whisker.cosmetics.*;
import lol.realcat.whisker.fx.*;
import lol.realcat.whisker.ui.*;
import com.llamalad7.mixinextras.injector.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.entity.*;
import net.minecraft.client.render.model.Model;

@Mixin(PlayerRenderer.class)
abstract class PlayerRendererMixin extends LivingEntityRenderer<ClientPlayerEntity> {
	private PlayerRendererMixin(EntityRenderDispatcher dispatcher, Model model, float shadow) {
		super(dispatcher, model, shadow);
	}

	@Inject(method = "<init>(Lnet/minecraft/client/render/entity/EntityRenderDispatcher;Z)V", at = @At("TAIL"))
	private void whisker$layer(EntityRenderDispatcher dispatcher, boolean thinArms, CallbackInfo ci) {
		addLayer(new CosmeticLayer((PlayerRenderer) (Object) this));
	}

	@Inject(method = "applyRotation(Lnet/minecraft/client/entity/living/player/ClientPlayerEntity;FFF)V", at = @At("TAIL"))
	private void whisker$emotePlace(ClientPlayerEntity player, float bob, float yaw, float tickDelta, CallbackInfo ci) {
		Emotes.place(player);
	}
}
