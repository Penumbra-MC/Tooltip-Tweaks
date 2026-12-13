package net.penumbra.tooltiptweaks.config.options;

import net.minecraft.ChatFormatting;

import static net.penumbra.tooltiptweaks.TooltipTweaks.isCreative;

public enum EffectDisplay implements TranslatableEnum {
    ALL_EFFECTS(ChatFormatting.GREEN),
    POSITIVE_EFFECTS_ONLY(ChatFormatting.YELLOW),
    CREATIVE_ONLY(ChatFormatting.YELLOW),
    DISABLED(ChatFormatting.RESET);

    private final ChatFormatting formatting;

    EffectDisplay(ChatFormatting formatting) {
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