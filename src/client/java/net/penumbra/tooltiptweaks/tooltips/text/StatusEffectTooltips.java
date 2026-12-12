package net.penumbra.tooltiptweaks.tooltips.text;

import com.mojang.datafixers.util.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.TippedArrowItem;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.OminousBottleAmplifier;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ClearAllStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.RemoveStatusEffectsConsumeEffect;
import net.penumbra.tooltiptweaks.TooltipTweaks;
import net.penumbra.tooltiptweaks.config.options.EffectDisplay;
import net.penumbra.tooltiptweaks.config.options.OtherEffectDisplay;

import java.util.ArrayList;
import java.util.List;

import static net.penumbra.tooltiptweaks.TooltipTweaks.creative;
import static net.penumbra.tooltiptweaks.tooltips.TooltipTweaksComponents.*;

public class StatusEffectTooltips implements TextTooltipProvider {

    private List<MobEffectInstance> statusEffects;
    private EffectDisplay style;

    @Override
    public void register(ItemStack stack, List<Component> lines) {
        gatherEffects(stack);
        boolean showEffects = EffectDisplay.canDisplay(style) && configAllows(stack) && TooltipTweaks.displayShows(stack, getEffectComponent(stack));

        if (showEffects) addAppliedStatusEffects(stack, lines);
        if (OtherEffectDisplay.canDisplay(config.otherEffectDisplay) && TooltipTweaks.displayShows(stack, DataComponents.CONSUMABLE)) addRemoveEffectTooltips(stack, lines);
        if (showEffects && OtherEffectDisplay.canDisplay(config.modifierDisplay)) addModifiers(lines);
    }

    public static boolean replacesVanillaEffects(ItemStack stack, DataComponentType<?> component) {
        return getEffectComponent(stack) == component && configAllows(stack);
    }

    private static boolean configAllows(ItemStack stack) {
        if (stack.getItem() instanceof PotionItem || stack.is(Items.OMINOUS_BOTTLE)) return config.updatePotionTooltips;
        if (stack.is(Items.TIPPED_ARROW) || stack.is(Items.SPECTRAL_ARROW)) return config.updateTippedArrowTooltips;

        return true;
    }

    private static DataComponentType<?> getEffectComponent(ItemStack stack) {
        if (stack.is(Items.SUSPICIOUS_STEW)) return DataComponents.SUSPICIOUS_STEW_EFFECTS;
        if (stack.getItem() instanceof PotionItem || stack.getItem() instanceof TippedArrowItem) return DataComponents.POTION_CONTENTS;
        if (stack.is(Items.OMINOUS_BOTTLE)) return DataComponents.OMINOUS_BOTTLE_AMPLIFIER;

        return DataComponents.CONSUMABLE;
    }

    public void gatherEffects(ItemStack stack) {
        DataComponentType<?> component = getEffectComponent(stack);
        style = config.foodEffectDisplay;

        if (component == DataComponents.SUSPICIOUS_STEW_EFFECTS) style = config.stewEffectDisplay;
        if (component == DataComponents.POTION_CONTENTS || component == DataComponents.OMINOUS_BOTTLE_AMPLIFIER) style = EffectDisplay.ALL_EFFECTS;

        statusEffects = getAppliedStatusEffects(stack, component).stream().filter((instance) -> style != EffectDisplay.POSITIVE_EFFECTS_ONLY || creative() || instance.getEffect().value().getCategory() != MobEffectCategory.HARMFUL).toList();
    }

    private List<MobEffectInstance> getAppliedStatusEffects(ItemStack stack, DataComponentType<?> component) {
        List<MobEffectInstance> effects = new ArrayList<>();

        if (stack.is(Items.SPECTRAL_ARROW)) {
            effects.add(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
            return effects;
        }

        if (!stack.has(component)) return effects;

        if (component == DataComponents.CONSUMABLE) {
            stack.get(DataComponents.CONSUMABLE).onConsumeEffects().forEach(entry -> {
                if (entry instanceof ApplyStatusEffectsConsumeEffect effect) effects.addAll(effect.effects());
            });
        }

        if (component == DataComponents.SUSPICIOUS_STEW_EFFECTS) {
            stack.get(DataComponents.SUSPICIOUS_STEW_EFFECTS).effects().forEach(effect -> effects.add(effect.createEffectInstance()));
        }

        if (component == DataComponents.POTION_CONTENTS) {
            stack.get(DataComponents.POTION_CONTENTS).getAllEffects().forEach(effects::add);
        }

        if (component == DataComponents.OMINOUS_BOTTLE_AMPLIFIER) {
            OminousBottleAmplifier amplifier = stack.get(DataComponents.OMINOUS_BOTTLE_AMPLIFIER);
            return List.of(new MobEffectInstance(MobEffects.BAD_OMEN, 120000, amplifier.value(), false, false, true));
        }

        return effects;
    }

    private void addAppliedStatusEffects(ItemStack stack, List<Component> lines) {
        boolean isPotion = stack.getItem() instanceof PotionItem;
        boolean isWaterBottle = isPotion && stack.get(DataComponents.POTION_CONTENTS).potion().isPresent() && stack.get(DataComponents.POTION_CONTENTS).potion().get() == Potions.WATER;

        if ((!isPotion && statusEffects.isEmpty()) || isWaterBottle) return;

        if (isPotion && statusEffects.isEmpty()) {
            addStatusEffectHeader(lines);
            lines.add(Component.literal(" ").append(Component.translatable("effect.none").withStyle(ChatFormatting.DARK_GRAY)));

            return;
        }

        if (minecraft.level != null) {
            addStatusEffectHeader(lines);

            statusEffects.forEach((instance) -> {
                MobEffectCategory category = instance.getEffect().value().getCategory();

                MutableComponent text = Component.translatable(instance.getDescriptionId());

                if (instance.getAmplifier() > 0)
                    text = Component.translatable("potion.withAmplifier", text, Component.translatable("potion.potency." + instance.getAmplifier()));

                if (!instance.endsWithin(20))
                    text = Component.translatable("potion.withDuration", text, MobEffectUtil.formatDuration(instance, stack.getOrDefault(DataComponents.POTION_DURATION_SCALE, 1.0F), minecraft.level.tickRateManager().tickrate()));

                ChatFormatting formatting = switch (category) {
                    case BENEFICIAL -> BENEFICIAL_STATUS_EFFECT_COLOR;
                    case NEUTRAL -> NEUTRAL_STATUS_EFFECT_COLOR;
                    default -> HARMFUL_STATUS_EFFECT_COLOR;
                };

                lines.add(Component.literal(" ").append(text.withStyle(formatting)));
            });
        }
    }

    public void addRemoveEffectTooltips(ItemStack stack, List<Component> lines) {
        if (stack.has(DataComponents.CONSUMABLE)) {
            Consumable component = stack.get(DataComponents.CONSUMABLE);

            component.onConsumeEffects().forEach((effect) -> {
                if (effect instanceof RemoveStatusEffectsConsumeEffect(HolderSet<MobEffect> effects)) {
                    effects.forEach((entry) -> {
                        addStatusEffectHeader(lines);
                        lines.add(Component.literal(" ").append(Component.translatable("tooltiptweaks.ui.removes_prefix", Component.translatable(entry.value().getDescriptionId())).withStyle(NEUTRAL_STATUS_EFFECT_COLOR)));
                    });
                }

                if (effect instanceof ClearAllStatusEffectsConsumeEffect) {
                    addStatusEffectHeader(lines);
                    lines.add(Component.literal(" ").append(Component.translatable("tooltiptweaks.ui.removes_all_effects").withStyle(NEUTRAL_STATUS_EFFECT_COLOR)));
                }
            });
        }
    }

    private void addModifiers(List<Component> lines) {
        if (statusEffects.isEmpty()) return;

        List<Pair<Holder<Attribute>, AttributeModifier>> modifiers = new ArrayList<>();
        statusEffects.forEach((instance) -> instance.getEffect().value().createModifiers(instance.getAmplifier(), (attribute, modifier) -> modifiers.add(new Pair<>(attribute, modifier))));

        if (modifiers.isEmpty()) return;

        addModifiersHeader(lines);

        modifiers.forEach((pair) -> {
            AttributeModifier modifier = pair.getSecond();
            double value = (modifier.operation() != AttributeModifier.Operation.ADD_MULTIPLIED_BASE && modifier.operation() != AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL) ? modifier.amount() : modifier.amount() * 100.0;
            String modifierKey = modifier.amount() > 0.0 ? "attribute.modifier.plus." : "attribute.modifier.take.";

            lines.add(Component.translatable(modifierKey + modifier.operation().id(), ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(Math.abs(value)), Component.translatable(pair.getFirst().value().getDescriptionId())).withStyle(modifier.amount() > 0.0 ? POSITIVE_MODIFIER_COLOR : NEGATIVE_MODIFIER_COLOR));
        });
    }
}