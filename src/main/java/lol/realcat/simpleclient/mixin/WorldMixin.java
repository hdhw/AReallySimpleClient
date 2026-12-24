package lol.realcat.simpleclient.mixin;

import lol.realcat.simpleclient.*;
import com.llamalad7.mixinextras.injector.*;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.client.*;
import net.minecraft.entity.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

import net.minecraft.world.World;
import net.minecraft.world.dimension.Dimension;

/** Changes how the sky looks to you. The server's own world is left alone. */
@Mixin(World.class)
abstract class WorldMixin {
	@Shadow @Final public Dimension dimension;
	@Shadow @Final public boolean isClient;

	@ModifyReturnValue(method = "getTimeOfDay(F)F", at = @At("RETURN"))
	private float simpleclient$time(float angle) {
		return isClient && Modules.TIME_CHANGER.enabled() ? dimension.getTimeOfDay((long) (Modules.HOUR.get() * 1000 + 18000) % 24000, 0) : angle;
	}

	@ModifyReturnValue(method = {"getRain(F)F", "getThunder(F)F"}, at = @At("RETURN"))
	private float simpleclient$weather(float strength) {
		return isClient && Modules.CLEAR_WEATHER.enabled() ? 0 : strength;
	}
}
