package lol.realcat.simpleclient.mixin;

import com.llamalad7.mixinextras.injector.*;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import lol.realcat.simpleclient.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.GameGui;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.scoreboard.ScoreboardObjective;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;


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
		if (!Modules.SCOREBOARD.enabled()) {
			ci.cancel();
			return;
		}
		// Grows from the right edge, halfway down, where the game puts it.
		float size = Modules.SCORE_SIZE.get().floatValue() / 100, middle = window.getHeight() / 2f;
		GlStateManager.pushMatrix();
		GlStateManager.translatef(window.getWidth(), middle - Modules.SCORE_UP.get().floatValue(), 0);
		GlStateManager.scalef(size, size, 1);
		GlStateManager.translatef(-window.getWidth(), -middle, 0);
	}

	@Inject(method = "renderScoreboardObjective", at = @At("TAIL"))
	private void simpleclient$sidebarDone(ScoreboardObjective objective, Window window, CallbackInfo ci) {
		GlStateManager.popMatrix();
	}

	@WrapWithCondition(method = "renderScoreboardObjective", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GameGui;fill(IIIII)V"))
	private boolean simpleclient$scoreBox(int x0, int y0, int x1, int y1, int color) {
		return Modules.SCORE_BACK.get();
	}

	@Inject(method = "renderPumpkinOverlay", at = @At("HEAD"), cancellable = true)
	private void simpleclient$pumpkin(CallbackInfo ci) {
		if (Modules.NO_PUMPKIN.enabled()) ci.cancel();
	}

	@Unique private double simpleclient$slot;
	@Unique private long simpleclient$slotAt;

	/** Only the box glides. The slot itself changes at once, as always. */
	@WrapOperation(method = "renderHotbar", at = @At(value = "INVOKE", ordinal = 1, target = "Lnet/minecraft/client/gui/GameGui;drawTexture(IIIIII)V"))
	private void simpleclient$glide(GameGui gui, int x, int y, int u, int v, int w, int h, Operation<Void> draw) {
		long now = System.nanoTime();
		double away = simpleclient$slot - x;
		simpleclient$slot = Modules.SMOOTH_HOTBAR.enabled() && Math.abs(away) < 200 ? x + away * Math.exp((simpleclient$slotAt - now) / 4e7) : x;
		simpleclient$slotAt = now;
		GlStateManager.pushMatrix();
		GlStateManager.translatef((float) (simpleclient$slot - x), 0, 0);
		draw.call(gui, x, y, u, v, w, h);
		GlStateManager.popMatrix();
	}

	@WrapWithCondition(method = "renderScoreboardObjective", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/TextRenderer;draw(Ljava/lang/String;III)I", ordinal = 1))
	private boolean simpleclient$scoreNumbers(TextRenderer font, String text, int x, int y, int color) {
		return Modules.SCORE_NUMBERS.get();
	}
}
