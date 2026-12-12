package net.penumbra.tooltiptweaks.config.options;

import net.minecraft.ChatFormatting;

public enum IconLocation implements TranslatableEnum {
    BELOW(ChatFormatting.GREEN),
    BESIDE(ChatFormatting.GREEN);

    private final ChatFormatting formatting;

    IconLocation(ChatFormatting formatting) {
        this.formatting = formatting;
    }

    @Override
    public ChatFormatting getFormatting() {
        return formatting;
    }
}