package net.penumbra.tooltiptweaks.config.options;

import net.minecraft.ChatFormatting;

public enum RepairCostDisplay implements TranslatableEnum {
    ENABLED(ChatFormatting.GREEN),
    ON_RELEVANT_MENUS(ChatFormatting.YELLOW),
    DISABLED(ChatFormatting.RESET);

    private final ChatFormatting formatting;

    RepairCostDisplay(ChatFormatting formatting) {
        this.formatting = formatting;
    }

    @Override
    public ChatFormatting getFormatting() {
        return formatting;
    }
}