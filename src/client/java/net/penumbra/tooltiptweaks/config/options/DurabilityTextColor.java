package net.penumbra.tooltiptweaks.config.options;

import net.minecraft.ChatFormatting;

public enum DurabilityTextColor implements TranslatableEnum {
    MULTICOLOR(ChatFormatting.GREEN),
    WHITE(ChatFormatting.RESET),
    GRAY(ChatFormatting.RESET);

    private final ChatFormatting formatting;

    DurabilityTextColor(ChatFormatting formatting) {
        this.formatting = formatting;
    }

    @Override
    public ChatFormatting getFormatting() {
        return formatting;
    }
}