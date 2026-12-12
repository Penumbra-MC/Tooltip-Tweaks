package net.penumbra.tooltiptweaks.config.options;

import static net.penumbra.tooltiptweaks.TooltipTweaks.creative;

public enum OtherEffectDisplay implements TranslatableEnum {
    ENABLED,
    CREATIVE_ONLY,
    DISABLED;

    public static boolean canDisplay(OtherEffectDisplay style) {
        if (style == DISABLED) return false;
        if (style == CREATIVE_ONLY) return creative();
        return true;
    }
}