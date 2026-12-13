package net.penumbra.tooltiptweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.penumbra.tooltiptweaks.config.TooltipTweaksConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemEnchantments.class)
public abstract class ItemEnchantmentsMixin {

    @WrapOperation(
            method = "addToTooltip",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/enchantment/Enchantment;getFullname(Lnet/minecraft/core/Holder;I)Lnet/minecraft/network/chat/Component;"
            )
    )
    private Component TooltipTweaks$modifyEnchantmentNameColor(Holder<Enchantment> holder, int level, Operation<Component> original) {
        Component component = original.call(holder, level);

        if (TooltipTweaksConfig.getInstance().updateEnchantmentTooltips) {
            TextColor color = component.getStyle().getColor();
            Component appended = component;

            if (color != null && color.equals(TextColor.fromLegacyFormat(ChatFormatting.GRAY))) {
                appended = component.copy().withStyle(ChatFormatting.BLUE);
            }

            component = CommonComponents.space().append(appended);
        }

        return component;
    }
}