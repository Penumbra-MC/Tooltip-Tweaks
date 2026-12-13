package net.penumbra.tooltiptweaks.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.penumbra.api.client.tooltip.TooltipLines;
import net.penumbra.tooltiptweaks.config.TooltipTweaksConfig;
import net.penumbra.tooltiptweaks.config.options.EffectDisplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @ModifyVariable(
            method = "addAttributeTooltips",
            at = @At("HEAD"),
            argsOnly = true
    )
    private Consumer<Component> TooltipTweaks$wrapConsumer(Consumer<Component> original) {
        Optional<List<Component>> lines = TooltipLines.getLines(original);

        if (lines.isPresent()) {
            return component -> {
                if (component != CommonComponents.EMPTY || !lines.get().contains(CommonComponents.EMPTY)) {
                    original.accept(component);
                }
            };
        }

        return original;
    }

    @WrapWithCondition(
            method = "addDetailsToTooltip",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/Item;appendHoverText(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/item/component/TooltipDisplay;Ljava/util/function/Consumer;Lnet/minecraft/world/item/TooltipFlag;)V"
            )
    )
    private boolean TooltipTweaks$hideReplacedHoverText(Item instance, ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> consumer, TooltipFlag flag) {
        return !TooltipTweaks$shouldHideHoverText(stack);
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
}