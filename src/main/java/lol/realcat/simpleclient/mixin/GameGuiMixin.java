package lol.realcat.simpleclient.mixin;

import lol.realcat.simpleclient.*;
import com.llamalad7.mixinextras.injector.*;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.*;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

import net.minecraft.client.gui.GameGui;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.Window;
import net.minecraft.scoreboard.ScoreboardObjective;

@Mixin(GameGui.class)
abstract class GameGuiMixin {
	@Unique private boolean simpleclient$crosshair;

	@Inject(method = "render", at = @At("TAIL"))
	private void simpleclient$hud(float tickDelta, CallbackInfo ci) {
		SimpleClient.renderHud(simpleclient$crosshair);
	}

	@ModifyReturnValue(method = "hasCrosshair", at = @At("RETURN"))
	private boolean simpleclient$crosshair(boolean shown) {
		simpleclient$crosshair = shown && Modules.CROSSHAIR.enabled();
		return shown && !simpleclient$crosshair;
	}

	@Inject(method = "renderBossBars", at = @At("HEAD"), cancellable = true)
	private void simpleclient$bossBar(CallbackInfo ci) {
		if (!Modules.BOSS_BAR.enabled()) ci.cancel();
	}

	@Inject(method = "renderScoreboardObjective", at = @At("HEAD"), cancellable = true)
	private void simpleclient$sidebar(ScoreboardObjective objective, Window window, CallbackInfo ci) {
		if (!Modules.SCOREBOARD.enabled()) ci.cancel();
	}

	@WrapWithCondition(method = "renderScoreboardObjective", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/TextRenderer;draw(Ljava/lang/String;III)I", ordinal = 1))
	private boolean simpleclient$scoreNumbers(TextRenderer font, String text, int x, int y, int color) {
		return Modules.SCORE_NUMBERS.get();
	}
}
