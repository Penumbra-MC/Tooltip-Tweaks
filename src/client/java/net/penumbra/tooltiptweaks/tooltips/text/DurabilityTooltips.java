package net.penumbra.tooltiptweaks.tooltips.text;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.penumbra.tooltiptweaks.TooltipTweaks;

import java.text.DecimalFormat;
import java.util.List;

public class DurabilityTooltips implements TextTooltipProvider {

    @Override
    public void register(ItemStack stack, List<Component> lines) {
        if (!stack.isDamaged() || !TooltipTweaks.displayShows(stack, DataComponents.DAMAGE)) return;

        double max = stack.getMaxDamage();
        double damage = stack.getDamageValue();

        double durability = max - damage;
        double percent = (durability / max) * 100;

        int intDurability = (int) durability;

        switch (config.durabilityStyle) {
            case PERCENTAGE -> {
                double step = Math.pow(10, -config.percentageDigits);
                double clamped = Math.clamp(percent, step, 100 - step);
                String value = getDurabilityDecimalFormat().format(clamped) + "%";

                addStyledComponent(lines, stack, durabilityComponent(value));
            }
            case FRACTION -> addStyledComponent(lines, stack, durabilityComponent(intDurability + " / " + (int) max));
            case DISABLED -> {}
        }

        if (config.displayUsesLeft && percent <= 25.0) {
            addStyledComponent(lines, stack, Component.translatable("tooltiptweaks.ui.uses_left", intDurability));
        }
    }

    private void addStyledComponent(List<Component> lines, ItemStack stack, MutableComponent value) {
        int color = getDurabilityTextColor(stack);
        MutableComponent styled = value.setStyle(value.getStyle().withColor(color));

        lines.add(styled);
    }

    private MutableComponent durabilityComponent(String args) {
        return Component.translatable("tooltiptweaks.ui.durability", args);
    }

    private DecimalFormat getDurabilityDecimalFormat() {
        StringBuilder string = new StringBuilder("#");

        for (int i = 0; i < config.percentageDigits; i++) {
            if (i == 0) {
                string.append(".");
            }

            string.append("#");
        }

        return new DecimalFormat(string.toString(), TooltipTweaks.DECIMAL_FORMAT_SYMBOLS);
    }

    private int getDurabilityTextColor(ItemStack stack) {
        return switch (config.durabilityTextColor) {
            case MULTICOLOR -> stack.getBarColor();
            case WHITE -> ChatFormatting.WHITE.getColor();
            case GRAY -> ChatFormatting.GRAY.getColor();
        };
    }
}