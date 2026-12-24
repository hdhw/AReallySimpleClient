package lol.realcat.simpleclient.mixin;

import com.llamalad7.mixinextras.injector.*;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import lol.realcat.simpleclient.*;
import lol.realcat.simpleclient.View;
import net.minecraft.client.*;
import net.minecraft.client.gui.chat.ChatGui;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerInventory;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
	@Shadow private int attackCooldown;

	@Inject(method = "init", at = @At("TAIL"))
	private void simpleclient$start(CallbackInfo ci) {
		SimpleClient.start((Minecraft) (Object) this);
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void simpleclient$tick(CallbackInfo ci) {
		SimpleClient.tick((Minecraft) (Object) this);
	}

	@Inject(method = "doAttack", at = @At("TAIL"))
	private void simpleclient$hitDelay(CallbackInfo ci) {
		if (Modules.HIT_DELAY.enabled() && attackCooldown == 10) attackCooldown = 0;
	}

	/** Menus are capped at 30 FPS in 1.8.9, which makes them feel laggy. */
	@ModifyExpressionValue(method = "getMaxFramerate", at = @At(value = "CONSTANT", args = "intValue=30"))
	private int simpleclient$menuFps(int cap) {
		return Modules.MENU_FPS.enabled() ? Modules.MENU_LIMIT.get().intValue() : cap;
	}

	@ModifyReturnValue(method = "getMaxFramerate", at = @At("RETURN"))
	private int simpleclient$background(int fps) {
		return Modules.BACKGROUND.enabled() && !org.lwjgl.opengl.Display.isActive() ? Math.min(fps, 30) : fps;
	}

	@WrapWithCondition(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/living/player/PlayerInventory;scrollInHotbar(I)V"))
	private boolean simpleclient$scroll(PlayerInventory inventory, int wheel) {
		return !View.scroll(wheel);
	}

	/** Java cleans up by itself when it needs to. Asking for it here only makes the game hang for a moment. */
	@WrapWithCondition(method = {"setWorld(Lnet/minecraft/client/world/ClientWorld;Ljava/lang/String;)V", "startGame"}, at = @At(value = "INVOKE", target = "Ljava/lang/System;gc()V", remap = false))
	private boolean simpleclient$cleanup() {
		return !Modules.FAST_SWITCH.enabled();
	}

	@WrapWithCondition(method = "openScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/chat/ChatGui;clear()V"))
	private boolean simpleclient$keepChat(ChatGui chat) {
		return !Modules.KEEP_CHAT.enabled();
	}
}
