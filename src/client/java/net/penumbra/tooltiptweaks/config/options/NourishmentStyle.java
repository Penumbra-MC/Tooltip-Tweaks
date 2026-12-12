package net.penumbra.tooltiptweaks.config.options;

import net.minecraft.ChatFormatting;

public enum NourishmentStyle implements TranslatableEnum {
    TEXT(ChatFormatting.GREEN),
    ICONS(ChatFormatting.GREEN);

    private final ChatFormatting formatting;

    NourishmentStyle(ChatFormatting formatting) {
        this.formatting = formatting;
    }

    @Override
    public ChatFormatting getFormatting() {
        return formatting;
    }
}