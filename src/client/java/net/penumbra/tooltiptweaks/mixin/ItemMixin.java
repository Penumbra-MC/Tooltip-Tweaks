package net.penumbra.tooltiptweaks.mixin;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.penumbra.tooltiptweaks.tooltips.ConvertibleTooltips;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(Item.class)
public abstract class ItemMixin {

    @Inject(method = "getTooltipImage", at = @At("HEAD"), cancellable = true)
    private void TooltipTweaks$getTooltipData(ItemStack stack, CallbackInfoReturnable<Optional<TooltipComponent>> info) {
        ConvertibleTooltips.ALL.stream().filter(data -> data.canDisplay(stack)).findFirst()
            .ifPresent(data -> info.setReturnValue(Optional.of(data.withStack(stack))));
    }
}