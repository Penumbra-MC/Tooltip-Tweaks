package net.penumbra.tooltiptweaks.config.options;

import net.minecraft.ChatFormatting;

public enum CrossbowDisplay implements TranslatableEnum {
    WHITE_ITEM_TEXT(ChatFormatting.GREEN),
    GRAY_ITEM_TEXT(ChatFormatting.GREEN),
    DISABLED(ChatFormatting.RESET);

    private final ChatFormatting formatting;

    CrossbowDisplay(ChatFormatting formatting) {
        this.formatting = formatting;
    }

    @Override
    public ChatFormatting getFormatting() {
        return formatting;
    }
}