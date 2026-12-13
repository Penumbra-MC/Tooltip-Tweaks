package net.penumbra.tooltiptweaks.tooltips.text;

import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.penumbra.api.client.tooltip.TooltipLines;
import net.penumbra.tooltiptweaks.config.TooltipTweaksConfig;
import net.penumbra.tooltiptweaks.tooltips.TooltipTweaksComponents;

import java.util.List;

public class EnchantmentTooltips {

    public static void addTrimSpacer(List<Component> lines) {
        if (TooltipTweaksConfig.getInstance().updateEnchantmentTooltips && !lines.contains(CommonComponents.EMPTY)) {
            lines.add(CommonComponents.EMPTY);
        }
    }

    public static void addEnchantmentsHeader(List<Component> lines) {
        if (TooltipTweaksConfig.getInstance().updateEnchantmentTooltips) {
            TooltipLines.addHeader(lines, TooltipTweaksComponents.ENCHANTMENTS_HEADER);
        }
    }
}