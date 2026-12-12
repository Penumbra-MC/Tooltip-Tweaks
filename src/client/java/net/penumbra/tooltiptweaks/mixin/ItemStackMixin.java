package net.penumbra.tooltiptweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.penumbra.tooltiptweaks.TooltipTweaks;
import net.penumbra.tooltiptweaks.config.TooltipTweaksConfig;
import net.penumbra.tooltiptweaks.config.options.DurabilityStyle;
import net.penumbra.tooltiptweaks.config.options.EffectDisplay;
import net.penumbra.tooltiptweaks.tooltips.TooltipLinesConsumer;
import net.penumbra.tooltiptweaks.tooltips.text.StatusEffectTooltips;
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

    @Inject(
            method = "getTooltipLines",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/List;add(Ljava/lang/Object;)Z",
                    shift = At.Shift.AFTER
            )
    )
    private void TooltipTweaks$appendBeforeHoverText(Item.TooltipContext context, Player player, TooltipFlag type, CallbackInfoReturnable<List<Component>> info, @Local List<Component> lines) {
        TooltipTweaks.appendBeforeHoverText((ItemStack) (Object) this, lines);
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

        if (display.shows(DataComponents.TRIM) && stack.has(DataComponents.TRIM)) return true;
        if (display.shows(DataComponents.ENCHANTMENTS) && stack.isEnchanted()) return true;
        return display.shows(DataComponents.STORED_ENCHANTMENTS) && !stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty();
    }

    @ModifyExpressionValue(method = "addDetailsToTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isDamaged()Z"))
    private boolean TooltipTweaks$hideAdvancedDurability(boolean original) {
        return original && TooltipTweaksConfig.getInstance().durabilityStyle == DurabilityStyle.DISABLED;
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

        if (consumer instanceof TooltipLinesConsumer tooltip) {
            TooltipTweaks.appendAfterHoverText(stack, tooltip.lines());
        } else {
            List<Component> lines = new ArrayList<>();
            TooltipTweaks.appendAfterHoverText(stack, lines);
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

    @Unique
    private static boolean TooltipTweaks$shouldHideHoverText(ItemStack stack) {
        if (stack.getCreatorNamespace().equals("farmersdelight") && stack.has(DataComponents.CONSUMABLE)) {
            List<ConsumeEffect> effects = stack.get(DataComponents.CONSUMABLE).onConsumeEffects();

            for (ConsumeEffect effect : effects) {
                if (effect instanceof ApplyStatusEffectsConsumeEffect) {
                    return stack.has(DataComponents.FOOD) ? !TooltipTweaksConfig.getInstance().foodEffectDisplay.equals(EffectDisplay.DISABLED) : TooltipTweaksConfig.getInstance().updatePotionTooltips;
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
    private void TooltipTweaks$appendAfterDetails(ItemStack instance, Item.TooltipContext context, TooltipDisplay display, @Nullable Player player, TooltipFlag flag, Consumer<Component> consumer, Operation<Void> original, @Local List<Component> lines) {
        original.call(instance, context, display, player, flag, new TooltipLinesConsumer(lines, consumer));
        TooltipTweaks.appendAfterDetails(instance, lines);
    }
}