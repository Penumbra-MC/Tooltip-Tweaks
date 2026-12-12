package net.penumbra.tooltiptweaks.config.options;

import net.minecraft.ChatFormatting;

public enum InstrumentDisplay implements TranslatableEnum {
    ENABLED(ChatFormatting.GREEN),
    WHILE_CARRYING_NOTE_BLOCKS(ChatFormatting.YELLOW),
    DISABLED(ChatFormatting.RESET);

    private final ChatFormatting formatting;

    InstrumentDisplay(ChatFormatting formatting) {
        this.formatting = formatting;
    }

    @Override
    public ChatFormatting getFormatting() {
        return formatting;
    }
}