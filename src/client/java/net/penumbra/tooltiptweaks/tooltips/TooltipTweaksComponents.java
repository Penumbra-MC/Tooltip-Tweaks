package net.penumbra.tooltiptweaks.tooltips;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;

public class TooltipTweaksComponents {

    public static final ChatFormatting NUTRITION_COLOR = ChatFormatting.GOLD;
    public static final FoodProperties CAKE_FOOD = new FoodProperties(14, 2.8F, false);

    public static final ChatFormatting NEUTRAL_STATUS_EFFECT_COLOR = ChatFormatting.BLUE;

    public static final Component WHEN_CONSUMED_HEADER = Component.translatable("tooltiptweaks.ui.when_consumed");
    public static final Component WHEN_FULLY_CONSUMED_HEADER = Component.translatable("tooltiptweaks.ui.when_fully_consumed");
    public static final Component STATUS_EFFECTS_HEADER = Component.translatable("tooltiptweaks.ui.status_effects");
    public static final Component MODIFIERS_HEADER = Component.translatable("tooltiptweaks.ui.modifiers");
    public static final Component ENCHANTMENTS_HEADER = Component.translatable("tooltiptweaks.ui.enchantments");
}