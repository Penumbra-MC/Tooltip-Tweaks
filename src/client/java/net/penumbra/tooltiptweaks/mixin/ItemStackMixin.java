package net.penumbra.tooltiptweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.penumbra.tooltiptweaks.TooltipTweaks;
import net.penumbra.tooltiptweaks.config.TooltipTweaksConfig;
import net.penumbra.tooltiptweaks.config.options.DurabilityStyle;
import net.penumbra.tooltiptweaks.config.options.EffectDisplay;
import net.penumbra.tooltiptweaks.tooltips.TooltipLinesConsumer;
import net.penumbra.tooltiptweaks.tooltips.text.StatusEffectTooltips;
import org.apache.commons.lang3.function.TriConsumer;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @ModifyVariable(
            method = "addAttributeTooltips",
            at = @At("HEAD"),
            argsOnly = true
    )
    private Consumer<Component> TooltipTweaks$wrapConsumer(Consumer<Component> original) {
        if (original instanceof TooltipLinesConsumer tooltip) {
            return component -> {
                if (component != CommonComponents.EMPTY || !tooltip.lines().contains(CommonComponents.EMPTY)) {
                    original.accept(component);
                }
            };
        }

        return original;
    }

    @WrapOperation(
            method = "addAttributeTooltips",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Lorg/apache/commons/lang3/function/TriConsumer;)V"
            )
    )
    private void TooltipTweaks$wrapModifierConsumer(ItemStack instance, EquipmentSlotGroup slot, TriConsumer<Holder<Attribute>, AttributeModifier, ItemAttributeModifiers.Display> consumer, Operation<Void> original, @Local(argsOnly = true) @Nullable Player player) {
        TriConsumer<Holder<Attribute>, AttributeModifier, ItemAttributeModifiers.Display> withEnchantmentDamage = (attribute, modifier, display) -> consumer.accept(attribute, TooltipTweaks$addEnchantmentDamage(modifier, player), display);
        original.call(instance, slot, withEnchantmentDamage);
    }

    @Unique
    private AttributeModifier TooltipTweaks$addEnchantmentDamage(AttributeModifier modifier, @Nullable Player player) {
        if (!TooltipTweaksConfig.getInstance().updateInnateAttributes || !modifier.is(Item.BASE_ATTACK_DAMAGE_ID)) {
            return modifier;
        } else {
            float baseDamage = player != null ? (float) player.getAttributeBaseValue(Attributes.ATTACK_DAMAGE) : 0.0F;
            float unenchantedDamage = baseDamage + (float) modifier.amount();

            MutableFloat damage = new MutableFloat(unenchantedDamage);
            RandomSource random = RandomSource.create();
            ItemStack stack = (ItemStack) (Object) this;

            EnchantmentHelper.runIterationOnItem(stack, (enchantment, level) -> {
                for (ConditionalEffect<EnchantmentValueEffect> effect : enchantment.value().getEffects(EnchantmentEffectComponents.DAMAGE)) {
                    if (effect.requirements().isEmpty()) {
                        damage.setValue(effect.effect().process(level, random, damage.floatValue()));
                    }
                }
            });

            return new AttributeModifier(modifier.id(), modifier.amount() + damage.floatValue() - unenchantedDamage, modifier.operation());
        }
    }

    @Inject(
            method = "getTooltipLines",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/List;add(Ljava/lang/Object;)Z",
                    shift = At.Shift.AFTER
            )
    )
    private void TooltipTweaks$appendBeforeHoverText(Item.TooltipContext context, @Nullable Player player, TooltipFlag flag,CallbackInfoReturnable<List<Component>> info, @Local List<Component> lines) {
        ItemStack stack = (ItemStack) (Object) this;
        TooltipTweaks.appendBeforeHoverText(stack, lines);
    }

    @Inject(
            method = "addDetailsToTooltip",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/core/component/DataComponents;TRIM:Lnet/minecraft/core/component/DataComponentType;",
                    opcode = Opcodes.GETSTATIC
            )
    )
    private void TooltipTweaks$addTrimAndEnchantmentsSpacer(Item.TooltipContext context, TooltipDisplay display, @Nullable Player player, TooltipFlag flag, Consumer<Component> consumer, CallbackInfo info) {
        if (TooltipTweaksConfig.getInstance().updateEnchantmentTooltips && TooltipTweaks$showsTrimOrEnchantments(display)) {
            consumer.accept(CommonComponents.EMPTY);
        }
    }

    @Unique
    private boolean TooltipTweaks$showsTrimOrEnchantments(TooltipDisplay display) {
        ItemStack stack = (ItemStack) (Object) this;

        boolean showsTrim = display.shows(DataComponents.TRIM) && stack.has(DataComponents.TRIM);
        boolean showsEnchantments = display.shows(DataComponents.ENCHANTMENTS) && stack.isEnchanted();
        boolean showsStoredEnchantments = display.shows(DataComponents.STORED_ENCHANTMENTS) && !stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty();

        return showsTrim || showsEnchantments || showsStoredEnchantments;
    }

    @ModifyExpressionValue(method = "addDetailsToTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isDamaged()Z"))
    private boolean TooltipTweaks$hideAdvancedDurability(boolean original) {
        return original && TooltipTweaksConfig.getInstance().durabilityStyle.equals(DurabilityStyle.DISABLED);
    }

    @WrapOperation(
            method = "addDetailsToTooltip",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/Item;appendHoverText(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/item/component/TooltipDisplay;Ljava/util/function/Consumer;Lnet/minecraft/world/item/TooltipFlag;)V"
            )
    )
    private void TooltipTweaks$appendAfterHoverText(Item instance, ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> consumer, TooltipFlag flag, Operation<Void> original) {
        if (!TooltipTweaks$shouldHideHoverText(stack)) {
            original.call(instance, stack, context, display, consumer, flag);
        }

        TooltipTweaks$append(stack, consumer, TooltipTweaks::appendAfterHoverText);
    }

    @Inject(method = "addDetailsToTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/TooltipFlag;isAdvanced()Z"))
    private void TooltipTweaks$appendBeforeAdvancedDetails(Item.TooltipContext context, TooltipDisplay display, @Nullable Player player, TooltipFlag flag, Consumer<Component> consumer, CallbackInfo info) {
        ItemStack stack = (ItemStack) (Object) this;
        TooltipTweaks$append(stack, consumer, TooltipTweaks::appendBeforeAdvancedDetails);
    }

    @Unique
    private static void TooltipTweaks$append(ItemStack stack, Consumer<Component> consumer, BiConsumer<ItemStack, List<Component>> appender) {
        if (consumer instanceof TooltipLinesConsumer tooltip) {
            appender.accept(stack, tooltip.lines());
        } else {
            List<Component> lines = new ArrayList<>();
            appender.accept(stack, lines);
            lines.forEach(consumer);
        }
    }

    @WrapWithCondition(
            method = "addDetailsToTooltip",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;addToTooltip(Lnet/minecraft/core/component/DataComponentType;Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/item/component/TooltipDisplay;Ljava/util/function/Consumer;Lnet/minecraft/world/item/TooltipFlag;)V"
            )
    )
    private boolean TooltipTweaks$hideReplacedEffects(ItemStack instance, DataComponentType<?> component, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> consumer, TooltipFlag flag) {
        return !StatusEffectTooltips.replacesVanillaEffects(instance, component);
    }

    @WrapWithCondition(
            method = "addDetailsToTooltip",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;addUnitComponentToTooltip(Lnet/minecraft/core/component/DataComponentType;Lnet/minecraft/network/chat/Component;Lnet/minecraft/world/item/component/TooltipDisplay;Ljava/util/function/Consumer;)V"
            )
    )
    private boolean TooltipTweaks$hideMovedUnbreakable(ItemStack instance, DataComponentType<?> component, Component line, TooltipDisplay display, Consumer<Component> consumer) {
        return component != DataComponents.UNBREAKABLE;
    }

    @Unique
    private static boolean TooltipTweaks$shouldHideHoverText(ItemStack stack) {
        if (stack.getCreatorNamespace().equals("farmersdelight") && stack.has(DataComponents.CONSUMABLE)) {
            List<ConsumeEffect> effects = stack.get(DataComponents.CONSUMABLE).onConsumeEffects();

            for (ConsumeEffect effect : effects) {
                if (effect instanceof ApplyStatusEffectsConsumeEffect) {
                    TooltipTweaksConfig config = TooltipTweaksConfig.getInstance();
                    return stack.has(DataComponents.FOOD) ? !config.foodEffectDisplay.equals(EffectDisplay.DISABLED) : config.updatePotionTooltips;
                }
            }
        }

        return false;
    }

    @WrapOperation(
            method = "getTooltipLines",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;addDetailsToTooltip(Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/item/component/TooltipDisplay;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/TooltipFlag;Ljava/util/function/Consumer;)V"
            )
    )
    private void TooltipTweaks$wrapLinesConsumer(ItemStack instance, Item.TooltipContext context, TooltipDisplay display, @Nullable Player player, TooltipFlag flag, Consumer<Component> consumer, Operation<Void> original, @Local List<Component> lines) {
        original.call(instance, context, display, player, flag, new TooltipLinesConsumer(lines, consumer));
    }
}