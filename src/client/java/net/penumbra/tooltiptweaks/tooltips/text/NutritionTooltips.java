package net.penumbra.tooltiptweaks.tooltips.text;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.penumbra.api.client.tooltip.TooltipLines;
import net.penumbra.tooltiptweaks.TooltipTweaks;
import net.penumbra.tooltiptweaks.config.options.NourishmentDisplay;
import net.penumbra.tooltiptweaks.config.options.NourishmentStyle;

import java.text.DecimalFormat;
import java.util.List;

import static net.penumbra.tooltiptweaks.tooltips.TooltipTweaksComponents.*;

public class NutritionTooltips implements TextTooltipProvider {

    @Override
    public void register(ItemStack stack, List<Component> lines) {
        if (config.nourishmentStyle != NourishmentStyle.TEXT || !TooltipTweaks.displayShows(stack, DataComponents.FOOD)) return;

        if (stack.is(Items.CAKE) && config.nourishmentDisplay != NourishmentDisplay.DISABLED) {
            TooltipLines.addHeader(lines, WHEN_FULLY_CONSUMED_HEADER, WHEN_CONSUMED_HEADER);
            addNutrition(lines, CAKE_FOOD.nutrition());
            if (config.nourishmentDisplay == NourishmentDisplay.NUTRITION_AND_SATURATION) addSaturation(lines, CAKE_FOOD.saturation());
        }

        if (stack.has(DataComponents.FOOD) && stack.has(DataComponents.CONSUMABLE)) {
            FoodProperties food = stack.get(DataComponents.FOOD);

            if (config.nourishmentDisplay != NourishmentDisplay.DISABLED) {
                TooltipLines.addHeader(lines, WHEN_CONSUMED_HEADER, WHEN_FULLY_CONSUMED_HEADER);
                addNutrition(lines, food.nutrition());
            }

            if (config.nourishmentDisplay == NourishmentDisplay.NUTRITION_AND_SATURATION) addSaturation(lines, food.saturation());
        }
    }

    private void addNutrition(List<Component> lines, int nutrition) {
        lines.add(CommonComponents.space().append(Component.translatable("tooltiptweaks.ui.nutrition", nutrition).withStyle(NUTRITION_COLOR)));
    }

    private void addSaturation(List<Component> lines, float saturation) {
        String formattedSaturation = new DecimalFormat("#.#", TooltipTweaks.DECIMAL_FORMAT_SYMBOLS).format(saturation);
        lines.add(CommonComponents.space().append(Component.translatable("tooltiptweaks.ui.saturation", formattedSaturation).withStyle(NUTRITION_COLOR)));
    }
}