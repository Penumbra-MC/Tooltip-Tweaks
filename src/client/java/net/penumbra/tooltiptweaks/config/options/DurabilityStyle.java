package net.penumbra.tooltiptweaks.config.options;

import net.minecraft.ChatFormatting;

public enum DurabilityStyle implements TranslatableEnum {
    PERCENTAGE(ChatFormatting.GREEN),
    FRACTION(ChatFormatting.GREEN),
    DISABLED(ChatFormatting.RESET);

    private final ChatFormatting formatting;

    DurabilityStyle(ChatFormatting formatting) {
        this.formatting = formatting;
    }

    @Override
    public ChatFormatting getFormatting() {
        return formatting;
    }
}