package net.penumbra.tooltiptweaks.config.options;

import net.minecraft.ChatFormatting;

import static net.penumbra.tooltiptweaks.TooltipTweaks.isCreative;

public enum OtherEffectDisplay implements TranslatableEnum {
    ENABLED(ChatFormatting.GREEN),
    CREATIVE_ONLY(ChatFormatting.YELLOW),
    DISABLED(ChatFormatting.RESET);

    private final ChatFormatting formatting;

    OtherEffectDisplay(ChatFormatting formatting) {
        this.formatting = formatting;
    }

    @Override
    public ChatFormatting getFormatting() {
        return formatting;
    }

    public boolean canDisplay() {
        if (this == DISABLED) return false;
        if (this == CREATIVE_ONLY) return isCreative();
        return true;
    }
}