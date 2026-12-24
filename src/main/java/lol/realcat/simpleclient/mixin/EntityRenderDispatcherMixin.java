package lol.realcat.simpleclient.mixin;

import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.living.ArmorStandEntity;
import com.llamalad7.mixinextras.injector.*;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.llamalad7.mixinextras.sugar.Local;
import lol.realcat.simpleclient.*;
import net.minecraft.client.*;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;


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
		if (Modules.HIDE_THINGS.enabled() && simpleclient$hides(entity)) {
			cir.setReturnValue(false);
			return;
		}
		if (!Modules.ENTITY_DISTANCE.enabled() || entity instanceof PlayerEntity) return;
		double dx = entity.x - cx, dy = entity.y - cy, dz = entity.z - cz, max = Modules.ENTITY_BLOCKS.get();
		if (dx * dx + dy * dy + dz * dz > max * max) cir.setReturnValue(false);
	}

	@Unique
	private static boolean simpleclient$hides(Entity e) {
		return switch (e) {
			case ItemFrameEntity f -> Modules.HIDE_FRAMES.get();
			case PaintingEntity p -> Modules.HIDE_PAINTINGS.get();
			// One that still flies can hit you, so it always shows.
			case ArrowEntity a -> Modules.HIDE_GROUND_ARROWS.get() && a.x == a.prevX && a.y == a.prevY && a.z == a.prevZ && a.ticks > 5;
			case ArmorStandEntity s -> Modules.HIDE_STANDS.get();
			case ExperienceOrbEntity o -> Modules.HIDE_ORBS.get();
			default -> false;
		};
	}
}
