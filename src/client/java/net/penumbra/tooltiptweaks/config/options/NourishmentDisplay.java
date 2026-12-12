package net.penumbra.tooltiptweaks.config.options;

import net.minecraft.ChatFormatting;

public enum NourishmentDisplay implements TranslatableEnum {
    NUTRITION_ONLY(ChatFormatting.GREEN),
    NUTRITION_AND_SATURATION(ChatFormatting.GREEN),
    DISABLED(ChatFormatting.RESET);

    private final ChatFormatting formatting;

    NourishmentDisplay(ChatFormatting formatting) {
        this.formatting = formatting;
    }

    @Override
    public ChatFormatting getFormatting() {
        return formatting;
    }
}