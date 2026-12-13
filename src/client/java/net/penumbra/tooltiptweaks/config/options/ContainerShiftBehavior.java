package net.penumbra.tooltiptweaks.config.options;

import net.minecraft.ChatFormatting;

public enum ContainerShiftBehavior implements TranslatableEnum {
    DISABLED(ChatFormatting.RESET),
    HIDE_UNTIL_SHIFT(ChatFormatting.GREEN),
    INVENTORY_ON_SHIFT(ChatFormatting.GREEN);

    private final ChatFormatting formatting;

    ContainerShiftBehavior(ChatFormatting formatting) {
        this.formatting = formatting;
    }

    @Override
    public ChatFormatting getFormatting() {
        return formatting;
    }
}