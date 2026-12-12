package net.penumbra.tooltiptweaks.config.options;

import net.minecraft.ChatFormatting;

import static net.penumbra.tooltiptweaks.TooltipTweaks.creative;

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

    public static boolean canDisplay(EffectDisplay style) {
        if (style == DISABLED) return false;
        if (style == CREATIVE_ONLY) return creative();
        return true;
    }
}