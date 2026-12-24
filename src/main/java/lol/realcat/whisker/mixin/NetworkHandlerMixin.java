package lol.realcat.whisker.mixin;

import lol.realcat.whisker.*;
import com.llamalad7.mixinextras.injector.*;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.client.*;
import net.minecraft.entity.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.s2c.play.*;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

@Mixin(ClientPlayNetworkHandler.class)
abstract class NetworkHandlerMixin {
	@Shadow private ClientWorld world;

	@ModifyArg(method = "handleChatMessage", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/chat/ChatGui;addMessage(Lnet/minecraft/text/Text;)V"))
	private Text whisker$chat(Text message) {
		AutoChat.onChat(message.getString());
		return Modules.CHAT_TIME.enabled() ? new LiteralText(AutoChat.clock()).append(message) : message;
	}

	@Inject(method = "handleTitles", at = @At("TAIL"))
	private void whisker$title(TitlesS2CPacket packet, CallbackInfo ci) {
		if (packet.getText() != null) AutoChat.onTitle(packet.getText().getString());
	}

	@Inject(method = "handleEntityEvent", at = @At("TAIL"))
	private void whisker$death(EntityEventS2CPacket packet, CallbackInfo ci) {
		Entity entity = packet.getEntity(world);
		if (entity != null && packet.getEvent() == 3) Combat.onDeath(entity);
	}
}
