package lol.realcat.simpleclient.mixin;

import com.llamalad7.mixinextras.injector.*;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import lol.realcat.simpleclient.*;
import lol.realcat.simpleclient.ChatTools;
import lol.realcat.simpleclient.Stats;
import net.minecraft.client.*;
import net.minecraft.client.gui.chat.ChatGui;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.*;
import net.minecraft.network.packet.s2c.play.*;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;


@Mixin(ClientPlayNetworkHandler.class)
abstract class NetworkHandlerMixin {
	@Shadow private ClientWorld world;

	@Unique private String simpleclient$last = "";
	@Unique private int simpleclient$times, simpleclient$line = 7_000_000;

	@WrapOperation(method = "handleChatMessage", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/chat/ChatGui;addMessage(Lnet/minecraft/text/Text;)V"))
	private void simpleclient$chat(ChatGui chat, Text message, Operation<Void> add) {
		String line = message.getString();
		AutoChat.onChat(line);
		if (ChatTools.hidden(line)) return;
		if (ChatTools.highlighted(line)) message = new LiteralText("\u00a7e\u00a7l> \u00a7r").append(message);
		Text shown = Modules.CHAT_TIME.enabled() ? new LiteralText(AutoChat.clock()).append(message) : message;
		if (!Modules.STACK_CHAT.enabled() || line.isBlank()) {
			simpleclient$last = "";
			add.call(chat, shown);
			return;
		}
		// The game swaps out a line when another one comes in under the same number.
		if (line.equals(simpleclient$last)) shown = new LiteralText("").append(shown).append(new LiteralText("\u00a77 (x" + ++simpleclient$times + ")"));
		else {
			simpleclient$last = line;
			simpleclient$times = 1;
			simpleclient$line++;
		}
		chat.addMessage(shown, simpleclient$line);
	}

	@Inject(method = "handleTitles", at = @At("TAIL"))
	private void simpleclient$title(TitlesS2CPacket packet, CallbackInfo ci) {
		if (packet.getText() != null) AutoChat.onTitle(packet.getText().getString());
	}

	@Inject(method = "handleEntityEvent", at = @At("TAIL"))
	private void simpleclient$death(EntityEventS2CPacket packet, CallbackInfo ci) {
		Entity entity = packet.getEntity(world);
		if (entity != null && packet.getEvent() == 3) Combat.onDeath(entity);
	}

	@Inject(method = "handleWorldTime", at = @At("TAIL"))
	private void simpleclient$time(CallbackInfo ci) {
		Stats.timePacket();
	}
}
