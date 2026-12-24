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

/** Gives every vanilla menu the client's button style. */
@Mixin(ButtonWidget.class)
abstract class ButtonWidgetMixin {
	@Shadow public int x, y;
	@Shadow protected int width, height;
	@Shadow public String message;
	@Shadow public boolean active, visible;
	@Shadow protected boolean hovered;

	@Unique private float simpleclient$glow;
	@Unique private long simpleclient$last;

	@Shadow protected abstract void renderBackground(Minecraft minecraft, int mouseX, int mouseY);

	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void simpleclient$render(Minecraft minecraft, int mouseX, int mouseY, CallbackInfo ci) {
		ci.cancel();
		if (!visible) return;
		hovered = Ui.inside(mouseX, mouseY, x, y, width, height);
		long now = System.nanoTime();
		simpleclient$glow += ((hovered && active ? 1 : 0) - simpleclient$glow) * (float) (1 - Math.exp((simpleclient$last - now) / 3.5e7));
		simpleclient$last = now;
		int base = active ? 0xE61A1524 : 0xA01A1524;
		Ui.round(x, y, width, height, 6, Ui.mix(base, Ui.ACCENT, simpleclient$glow), Ui.mix(base, Ui.ROSE, simpleclient$glow));
		GlStateManager.color4f(1, 1, 1, 1);
		renderBackground(minecraft, mouseX, mouseY);
		// Some labels carry Minecraft's colour codes, which only its own font understands.
		Type.BODY.center(message.replaceAll("\u00a7.", ""), x, width, y + height / 2.0, active ? Ui.mix(Ui.TEXT, Ui.ON_ACCENT, simpleclient$glow) : 0xFF857B92);
	}
}
