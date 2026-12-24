package lol.realcat.simpleclient.mixin;

import com.llamalad7.mixinextras.injector.*;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import lol.realcat.simpleclient.*;
import lol.realcat.simpleclient.ChatTools;
import lol.realcat.simpleclient.ui.Ui;
import net.minecraft.client.*;
import net.minecraft.client.gui.overlay.PlayerTabOverlay;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.entity.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;


@Mixin(PlayerTabOverlay.class)
abstract class PlayerTabOverlayMixin {
	/** The room each row keeps for the ping bars. */
	@ModifyExpressionValue(method = "render", at = @At(value = "CONSTANT", args = "intValue=13"))
	private int simpleclient$room(int bars) {
		return Modules.TAB_PING.enabled() ? 28 : bars;
	}

	@Inject(method = "renderPing", at = @At("HEAD"), cancellable = true)
	private void simpleclient$number(int width, int x, int y, PlayerInfo player, CallbackInfo ci) {
		if (!Modules.TAB_PING.enabled()) return;
		int ping = player.getPing();
		String text = ping < 0 ? "?" : String.valueOf(Math.min(ping, 9999));
		Ui.shadowText(text, x + width - 1 - Ui.font().getWidth(text), y, ping < 0 ? 0xFFA99DB8 : ping < 80 ? 0xFF6BE58A : ping < 160 ? 0xFFFFC94D : 0xFFFF5A5F);
		ci.cancel();
	}

	@ModifyReturnValue(method = "getDisplayName", at = @At("RETURN"))
	private String simpleclient$friend(String name, PlayerInfo player) {
		return ChatTools.friend(player.getProfile().getName()) ? "\u00a7e\u2605 \u00a7r" + name : name;
	}
}
