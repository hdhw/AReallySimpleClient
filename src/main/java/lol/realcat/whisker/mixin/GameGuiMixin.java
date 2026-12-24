package lol.realcat.whisker.mixin;

import lol.realcat.whisker.*;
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
	@Unique private boolean whisker$crosshair;

	@Inject(method = "render", at = @At("TAIL"))
	private void whisker$hud(float tickDelta, CallbackInfo ci) {
		Whisker.renderHud(whisker$crosshair);
	}

	@ModifyReturnValue(method = "hasCrosshair", at = @At("RETURN"))
	private boolean whisker$crosshair(boolean shown) {
		whisker$crosshair = shown && Modules.CROSSHAIR.enabled();
		return shown && !whisker$crosshair;
	}

	@Inject(method = "renderBossBars", at = @At("HEAD"), cancellable = true)
	private void whisker$bossBar(CallbackInfo ci) {
		if (!Modules.BOSS_BAR.enabled()) ci.cancel();
	}

	@Inject(method = "renderScoreboardObjective", at = @At("HEAD"), cancellable = true)
	private void whisker$sidebar(ScoreboardObjective objective, Window window, CallbackInfo ci) {
		if (!Modules.SCOREBOARD.enabled()) ci.cancel();
	}

	@WrapWithCondition(method = "renderScoreboardObjective", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/TextRenderer;draw(Ljava/lang/String;III)I", ordinal = 1))
	private boolean whisker$scoreNumbers(TextRenderer font, String text, int x, int y, int color) {
		return Modules.SCORE_NUMBERS.get();
	}
}
