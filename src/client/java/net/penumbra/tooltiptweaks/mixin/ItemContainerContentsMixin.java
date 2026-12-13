package net.penumbra.tooltiptweaks.mixin;

import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.penumbra.tooltiptweaks.config.options.ContainerStyle;
import net.penumbra.tooltiptweaks.tooltips.text.ContainerTooltips;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(ItemContainerContents.class)
public abstract class ItemContainerContentsMixin {

    @Inject(method = "addToTooltip", at = @At("HEAD"), cancellable = true)
    private void TooltipTweaks$hideVanillaContents(Item.TooltipContext context, Consumer<Component> consumer, TooltipFlag flag, DataComponentGetter getter, CallbackInfo info) {
        if (!ContainerTooltips.currentStyle().equals(ContainerStyle.VANILLA) || !ContainerTooltips.showsContents()) {
            info.cancel();
        }
    }
}