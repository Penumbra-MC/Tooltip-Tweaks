package net.penumbra.tooltiptweaks.tooltips.text;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.inventory.GrindstoneScreen;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.penumbra.tooltiptweaks.TooltipTweaks;

import java.util.List;

import static net.penumbra.tooltiptweaks.TooltipTweaks.isCreative;

public class RepairCostTooltip implements TextTooltipProvider {

    @Override
    public void register(ItemStack stack, List<Component> lines) {
        if (canDisplay(stack)) {
            int repairCost = stack.getOrDefault(DataComponents.REPAIR_COST, 0);

            if (repairCost >= 1) {
                int color = getRepairCostTextColor(repairCost);

                Component value = Component.literal(String.valueOf(repairCost)).withColor(color);
                Component message = Component.translatable("tooltiptweaks.ui.repair_cost", value).withStyle(ChatFormatting.GRAY);

                if (!isCreative() && repairCost + 1 >= 40) {
                    message = Component.translatable("tooltiptweaks.ui.cannot_repair").withColor(color);
                }

                lines.add(message);
            }
        }
    }

    private boolean canDisplay(ItemStack stack) {
        if (TooltipTweaks.shows(stack, DataComponents.REPAIR_COST)) {
            return switch (config.repairCostDisplay) {
                case ENABLED -> true;
                case ON_RELEVANT_MENUS -> minecraft.screen instanceof ItemCombinerScreen || minecraft.screen instanceof GrindstoneScreen;
                case DISABLED -> false;
            };
        }

        return false;
    }

    private int getRepairCostTextColor(int repairCost) {
        float max = 36;
        float capped = Math.min(repairCost, max);
        float percentage = (max - capped) / max;

        return Mth.hsvToRgb(percentage / 5, 1, 1);
    }
}