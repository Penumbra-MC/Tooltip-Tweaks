package net.penumbra.tooltiptweaks.tooltips.text;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.ItemStack;
import net.penumbra.tooltiptweaks.TooltipTweaks;

import java.util.List;

public class AxolotlVariantTooltip implements TextTooltipProvider {

    @Override
    public void register(ItemStack stack, List<Component> lines) {
        if (!config.displayAxolotlVariants || !TooltipTweaks.shows(stack, DataComponents.AXOLOTL_VARIANT)) return;

        Axolotl.Variant variant = stack.get(DataComponents.AXOLOTL_VARIANT);
        MutableComponent value = Component.translatable("tooltiptweaks.ui.axolotl." + variant.getName());
        MutableComponent formatted = Component.translatable("tooltiptweaks.ui.axolotl.value_formatted", value);

        lines.add(formatted.withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY));
    }
}