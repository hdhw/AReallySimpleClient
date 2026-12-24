package lol.realcat.simpleclient.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import lol.realcat.simpleclient.ChatTools;
import lol.realcat.simpleclient.Modules;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(EntityRenderer.class)
abstract class EntityRendererMixin {
	private static final String TAG = "renderNameTag(Lnet/minecraft/entity/Entity;Ljava/lang/String;DDDI)V";

	@ModifyExpressionValue(method = TAG, at = @At(value = "CONSTANT", args = "floatValue=0.25"))
	private float simpleclient$box(float dark) {
		return Modules.CLEAN_NAMES.enabled() ? 0 : dark;
	}

	@ModifyVariable(method = TAG, at = @At("HEAD"), argsOnly = true)
	private String simpleclient$friend(String text, Entity who) {
		// The score under a name comes through here as well.
		return who instanceof PlayerEntity && text.contains(who.getName()) && ChatTools.friend(who.getName()) ? "\u00a7e\u2605 \u00a7r" + text : text;
	}
}
