package net.penumbra.tooltiptweaks.config.options;

import static net.penumbra.tooltiptweaks.TooltipTweaks.creative;

public enum EffectDisplay implements TranslatableEnum {
    ALL_EFFECTS,
    POSITIVE_EFFECTS_ONLY,
    CREATIVE_ONLY,
    DISABLED;

    public static boolean canDisplay(EffectDisplay style) {
        if (style == DISABLED) return false;
        if (style == CREATIVE_ONLY) return creative();
        return true;
    }
}