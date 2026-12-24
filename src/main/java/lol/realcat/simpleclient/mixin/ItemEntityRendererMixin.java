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
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.model.block.BakedModel;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;

@Mixin(ItemEntityRenderer.class)
abstract class ItemEntityRendererMixin {
	@Shadow
	private int scaledStackSize(ItemStack stack) {
		throw new AssertionError();
	}

	/** Takes the place of the bobbing and spinning. */
	@Inject(method = "applyItemBobbing", at = @At("HEAD"), cancellable = true)
	private void simpleclient$physics(ItemEntity item, double x, double y, double z, float tickDelta, BakedModel model, CallbackInfoReturnable<Integer> cir) {
		if (!Modules.ITEM_PHYSICS.enabled()) return;
		boolean block = model.isGui3d(), resting = item.onGround || item.isInWater();
		// Every item lands a little differently, and always the same way.
		float turn = item.getNetworkId() * 137 % 360;
		GlStateManager.translatef((float) x, (float) y + lol.realcat.simpleclient.fx.WorldFx.snow(item.world, item.x, item.y, item.z) + (block ? 0.12f : 0.03f), (float) z);
		GlStateManager.rotatef(turn, 0, 1, 0);
		if (!resting) GlStateManager.rotatef((item.getAge() + tickDelta) * 14, 1, 0.3f, 0);
		else if (!block) GlStateManager.rotatef(90, 1, 0, 0);
		GlStateManager.color4f(1, 1, 1, 1);
		cir.setReturnValue(scaledStackSize(item.getItem()));
	}
}
