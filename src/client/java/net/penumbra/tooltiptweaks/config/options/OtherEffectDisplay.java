package net.penumbra.tooltiptweaks.config.options;

import net.minecraft.ChatFormatting;

import static net.penumbra.tooltiptweaks.TooltipTweaks.creative;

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

    public static boolean canDisplay(OtherEffectDisplay style) {
        if (style == DISABLED) return false;
        if (style == CREATIVE_ONLY) return creative();
        return true;
    }
}