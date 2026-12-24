package lol.realcat.whisker.mixin;

import java.util.List;
import lol.realcat.whisker.*;
import lol.realcat.whisker.cosmetics.*;
import lol.realcat.whisker.ui.*;
import com.llamalad7.mixinextras.injector.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.entity.living.LivingEntity;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
	@ModifyReturnValue(method = "getArmSwingDuration", at = @At("RETURN"))
	private int whisker$swingSpeed(int ticks) {
		return Modules.HAND_VIEW.enabled() && (Object) this == Minecraft.getInstance().player ? Math.max(1, Math.round(ticks * 100 / Modules.SWING_SPEED.get().floatValue())) : ticks;
	}
}
