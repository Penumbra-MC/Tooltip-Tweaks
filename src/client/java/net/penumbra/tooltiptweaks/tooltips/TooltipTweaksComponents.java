package net.penumbra.tooltiptweaks.tooltips;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;

import java.util.List;

public class TooltipTweaksComponents {

    public static final ChatFormatting NUTRITION_COLOR = ChatFormatting.GOLD;
    public static final FoodProperties CAKE_FOOD = new FoodProperties(14, 2.8F, false);
    
    public static final ChatFormatting NEUTRAL_STATUS_EFFECT_COLOR = ChatFormatting.BLUE;

    public static final Component WHEN_CONSUMED_HEADER = Component.translatable("tooltiptweaks.ui.when_consumed").withStyle(ChatFormatting.GRAY);
    public static final Component WHEN_FULLY_CONSUMED_HEADER = Component.translatable("tooltiptweaks.ui.when_fully_consumed").withStyle(ChatFormatting.GRAY);
    public static final Component STATUS_EFFECTS_HEADER = Component.translatable("tooltiptweaks.ui.status_effects").withStyle(ChatFormatting.GRAY);
    public static final Component MODIFIERS_HEADER = Component.translatable("tooltiptweaks.ui.modifiers").withStyle(ChatFormatting.GRAY);

    public static final Component UNSHIFTED_TEXT = Component.translatable("tooltiptweaks.ui.unshifted").withStyle(ChatFormatting.GRAY);

    public static final List<Component> HEADER_TEXTS = List.of(WHEN_CONSUMED_HEADER, WHEN_FULLY_CONSUMED_HEADER, STATUS_EFFECTS_HEADER, MODIFIERS_HEADER);

    public static void tryAddSpace(List<Component> lines) {
        for (Component header : HEADER_TEXTS) if (lines.contains(header)) return;
        lines.add(CommonComponents.EMPTY);
    }

    public static void addConsumedHeader(List<Component> lines, boolean whenFullyConsumed) {
        if (lines.contains(WHEN_FULLY_CONSUMED_HEADER) || lines.contains(WHEN_CONSUMED_HEADER)) return;

        tryAddSpace(lines);
        lines.add((whenFullyConsumed ? WHEN_FULLY_CONSUMED_HEADER : WHEN_CONSUMED_HEADER).copy());
    }

    public static void addStatusEffectHeader(List<Component> lines) {
        if (lines.contains(STATUS_EFFECTS_HEADER)) return;

        tryAddSpace(lines);
        lines.add(STATUS_EFFECTS_HEADER.copy());
    }

    public static void addModifiersHeader(List<Component> lines) {
        if (lines.contains(MODIFIERS_HEADER)) return;

        tryAddSpace(lines);
        lines.add(MODIFIERS_HEADER.copy());
    }
}
