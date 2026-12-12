package net.penumbra.tooltiptweaks.config.options;

import net.minecraft.ChatFormatting;

public enum ClockTimeDisplay implements TranslatableEnum {
    TWELVE_HOUR(ChatFormatting.GREEN),
    TWENTY_FOUR_HOUR(ChatFormatting.GREEN),
    DISABLED(ChatFormatting.RESET);

    private final ChatFormatting formatting;

    ClockTimeDisplay(ChatFormatting formatting) {
        this.formatting = formatting;
    }

    @Override
    public ChatFormatting getFormatting() {
        return formatting;
    }
}