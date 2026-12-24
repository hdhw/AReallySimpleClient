package lol.realcat.whisker.mixin;

import lol.realcat.whisker.*;
import com.llamalad7.mixinextras.injector.*;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.*;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;

@Mixin(EntityRenderDispatcher.class)
abstract class EntityRenderDispatcherMixin {
	@Inject(method = "prepare", at = @At("HEAD"))
	private void whisker$freelookStart(World world, TextRenderer font, Entity camera, Entity target, GameOptions options, float tickDelta, CallbackInfo ci) {
		View.begin(camera);
	}

	@Inject(method = "prepare", at = @At("RETURN"))
	private void whisker$freelookEnd(World world, TextRenderer font, Entity camera, Entity target, GameOptions options, float tickDelta, CallbackInfo ci) {
		View.end(camera);
	}

	@Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
	private void whisker$distance(Entity entity, Culler view, double cx, double cy, double cz, CallbackInfoReturnable<Boolean> cir) {
		if (!Modules.ENTITY_DISTANCE.enabled() || entity instanceof PlayerEntity) return;
		double dx = entity.x - cx, dy = entity.y - cy, dz = entity.z - cz, max = Modules.ENTITY_BLOCKS.get();
		if (dx * dx + dy * dy + dz * dz > max * max) cir.setReturnValue(false);
	}
}
