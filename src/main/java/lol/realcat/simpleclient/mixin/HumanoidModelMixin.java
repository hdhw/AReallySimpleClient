package lol.realcat.simpleclient.mixin;

import java.util.List;
import lol.realcat.simpleclient.*;
import lol.realcat.simpleclient.cosmetics.*;
import lol.realcat.simpleclient.ui.*;
import com.llamalad7.mixinextras.injector.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import lol.realcat.simpleclient.fx.Emotes;
import net.minecraft.client.render.model.entity.HumanoidModel;

@Mixin(HumanoidModel.class)
abstract class HumanoidModelMixin {
	@Inject(method = "setupAnimation", at = @At("TAIL"))
	private void simpleclient$emote(float walk, float walkSpeed, float bob, float yaw, float pitch, float scale, Entity who, CallbackInfo ci) {
		Emotes.pose((HumanoidModel) (Object) this, who);
	}
}
