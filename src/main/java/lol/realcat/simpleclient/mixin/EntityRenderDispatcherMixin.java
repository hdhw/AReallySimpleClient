package lol.realcat.simpleclient.mixin;

import lol.realcat.simpleclient.*;
import com.llamalad7.mixinextras.injector.*;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.*;
import net.minecraft.entity.Entity;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.util.math.Box;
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
	private void simpleclient$freelookStart(World world, TextRenderer font, Entity camera, Entity target, GameOptions options, float tickDelta, CallbackInfo ci) {
		View.begin(camera);
	}

	@Inject(method = "prepare", at = @At("RETURN"))
	private void simpleclient$freelookEnd(World world, TextRenderer font, Entity camera, Entity target, GameOptions options, float tickDelta, CallbackInfo ci) {
		View.end(camera);
	}

	@ModifyExpressionValue(method = "render(Lnet/minecraft/entity/Entity;DDDFFZ)Z", at = @At(value = "FIELD", target = "Lnet/minecraft/client/render/entity/EntityRenderDispatcher;renderHitboxes:Z"))
	private boolean simpleclient$hitboxes(boolean on) {
		return on || Modules.HITBOXES.enabled();
	}

	@WrapOperation(method = "renderHitbox", at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/render/world/WorldRenderer;renderOutlineShape(Lnet/minecraft/util/math/Box;IIII)V"))
	private void simpleclient$boxColor(Box box, int r, int g, int b, int a, Operation<Void> draw) {
		int rgb = Modules.HITBOXES.enabled() ? Colors.of(Modules.HITBOX_COLOR.get()) : 0xFFFFFF;
		draw.call(box, rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, a);
	}

	@Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
	private void simpleclient$distance(Entity entity, Culler view, double cx, double cy, double cz, CallbackInfoReturnable<Boolean> cir) {
		if (!Modules.ENTITY_DISTANCE.enabled() || entity instanceof PlayerEntity) return;
		double dx = entity.x - cx, dy = entity.y - cy, dz = entity.z - cz, max = Modules.ENTITY_BLOCKS.get();
		if (dx * dx + dy * dy + dz * dz > max * max) cir.setReturnValue(false);
	}
}
