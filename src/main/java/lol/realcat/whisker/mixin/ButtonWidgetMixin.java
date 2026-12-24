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

/** Gives every vanilla menu the client's button style. */
@Mixin(ButtonWidget.class)
abstract class ButtonWidgetMixin {
	@Shadow public int x, y;
	@Shadow protected int width, height;
	@Shadow public String message;
	@Shadow public boolean active, visible;
	@Shadow protected boolean hovered;

	@Unique private float whisker$glow;
	@Unique private long whisker$last;

	@Shadow protected abstract void renderBackground(Minecraft minecraft, int mouseX, int mouseY);

	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void whisker$render(Minecraft minecraft, int mouseX, int mouseY, CallbackInfo ci) {
		ci.cancel();
		if (!visible) return;
		hovered = Ui.inside(mouseX, mouseY, x, y, width, height);
		long now = System.nanoTime();
		whisker$glow += ((hovered && active ? 1 : 0) - whisker$glow) * (float) (1 - Math.exp((whisker$last - now) / 3.5e7));
		whisker$last = now;
		int base = active ? 0xE61A1524 : 0xA01A1524;
		Ui.round(x, y, width, height, 6, Ui.mix(base, Ui.ACCENT, whisker$glow), Ui.mix(base, Ui.ROSE, whisker$glow));
		GlStateManager.color4f(1, 1, 1, 1);
		renderBackground(minecraft, mouseX, mouseY);
		// Some labels carry Minecraft's colour codes, which only its own font understands.
		Type.BODY.center(message.replaceAll("\u00a7.", ""), x, width, y + height / 2.0, active ? Ui.mix(Ui.TEXT, Ui.ON_ACCENT, whisker$glow) : 0xFF857B92);
	}
}
