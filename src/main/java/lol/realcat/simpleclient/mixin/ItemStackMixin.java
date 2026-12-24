package lol.realcat.simpleclient.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.List;
import lol.realcat.simpleclient.Modules;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
abstract class ItemStackMixin {
	@ModifyReturnValue(method = "getTooltip", at = @At("RETURN"))
	private List<String> simpleclient$details(List<String> lines, PlayerEntity player, boolean advanced) {
		if (!Modules.ITEM_DETAILS.enabled()) return lines;
		ItemStack self = (ItemStack) (Object) this;
		// F3+H already adds the durability of worn items.
		if (self.isDamageable() && !(advanced && self.isDamaged())) lines.add("\u00a77Durability " + (self.getMaxDamage() - self.getDamage()) + " of " + self.getMaxDamage());
		for (String line : Modules.food(self)) lines.add("\u00a77" + line);
		return lines;
	}
}
