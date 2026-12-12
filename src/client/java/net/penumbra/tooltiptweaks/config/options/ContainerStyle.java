package net.penumbra.tooltiptweaks.config.options;

import net.minecraft.ChatFormatting;

public enum ContainerStyle implements TranslatableEnum {
    LIST_PER_ITEM(ChatFormatting.GREEN),
    LIST_PER_STACK(ChatFormatting.GREEN),
    INVENTORY(ChatFormatting.GREEN),
    VANILLA(ChatFormatting.RESET);

    private final ChatFormatting formatting;

    ContainerStyle(ChatFormatting formatting) {
        this.formatting = formatting;
    }

    @Override
    public ChatFormatting getFormatting() {
        return formatting;
    }
}