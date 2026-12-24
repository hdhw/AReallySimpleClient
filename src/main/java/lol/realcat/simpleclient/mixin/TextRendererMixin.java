package lol.realcat.simpleclient.mixin;

import lol.realcat.simpleclient.ChatTools;
import net.minecraft.client.render.TextRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(TextRenderer.class)
abstract class TextRendererMixin {
	@ModifyVariable(method = {"draw(Ljava/lang/String;FFIZ)I", "getWidth(Ljava/lang/String;)I"}, at = @At("HEAD"), argsOnly = true)
	private String simpleclient$nick(String text) {
		return ChatTools.nick(text);
	}
}
