package lol.realcat.simpleclient.mixin;

import java.util.List;
import lol.realcat.simpleclient.*;
import lol.realcat.simpleclient.cosmetics.*;
import lol.realcat.simpleclient.fx.*;
import lol.realcat.simpleclient.ui.*;
import com.llamalad7.mixinextras.injector.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

import net.minecraft.client.render.Culler;
import net.minecraft.client.render.world.WorldRenderer;

@Mixin(WorldRenderer.class)
abstract class WorldRendererMixin {
	@Inject(method = "renderEntities", at = @At("TAIL"))
	private void simpleclient$pet(Entity camera, Culler culler, float tickDelta, CallbackInfo ci) {
		PetFollower.render(tickDelta);
		MiniYou.render(tickDelta);
	}

	@Inject(method = "renderSky(FI)V", at = @At("HEAD"), cancellable = true)
	private void simpleclient$sky(float tickDelta, int pass, CallbackInfo ci) {
		if (!Sky.replaces(Minecraft.getInstance())) return;
		Sky.render(Minecraft.getInstance());
		ci.cancel();
	}

	@Inject(method = "renderSky(FI)V", at = @At("TAIL"))
	private void simpleclient$shootingStars(float tickDelta, int pass, CallbackInfo ci) {
		Sky.overlay(Minecraft.getInstance());
	}

	@WrapOperation(method = "renderBlockOutline", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;color4f(FFFF)V"))
	private void simpleclient$outlineColor(float r, float g, float b, float a, Operation<Void> set) {
		int rgb = Modules.BLOCK_OUTLINE.enabled() ? Colors.of(Modules.OUTLINE_COLOR.get()) : 0;
		if (rgb == 0) set.call(r, g, b, a);
		else set.call((rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f, 0.9f);
	}

	@WrapOperation(method = "renderBlockOutline", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glLineWidth(F)V", remap = false))
	private void simpleclient$outlineWidth(float width, Operation<Void> set) {
		set.call(Modules.BLOCK_OUTLINE.enabled() ? Modules.OUTLINE_WIDTH.get().floatValue() : width);
	}
}
