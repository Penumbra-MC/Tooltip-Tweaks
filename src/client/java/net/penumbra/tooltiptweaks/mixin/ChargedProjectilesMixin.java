package net.penumbra.tooltiptweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.TooltipDisplay;
import net.penumbra.tooltiptweaks.config.TooltipTweaksConfig;
import net.penumbra.tooltiptweaks.config.options.CrossbowDisplay;
import net.penumbra.tooltiptweaks.tooltips.TooltipLinesConsumer;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Mixin(ChargedProjectiles.class)
public abstract class ChargedProjectilesMixin {

    @WrapOperation(
            method = "addProjectileTooltip",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/network/chat/MutableComponent;"
            )
    )
    private static MutableComponent TooltipTweaks$recolorProjectilePrefix(String string, Object[] objects, Operation<MutableComponent> original) {
        MutableComponent component = original.call(string, objects);

        if (!TooltipTweaksConfig.getInstance().crossbowDisplay.equals(CrossbowDisplay.DISABLED)) {
            return component.withStyle(ChatFormatting.GRAY);
        }

        return component;
    }

    @WrapOperation(
            method = "addProjectileTooltip",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;getDisplayName()Lnet/minecraft/network/chat/Component;"
            )
    )
    private static Component TooltipTweaks$recolorProjectileName(ItemStack stack, Operation<Component> original) {
        Component component = original.call(stack);

        return switch (TooltipTweaksConfig.getInstance().crossbowDisplay) {
            case WHITE_ITEM_TEXT -> component.copy().withStyle(ChatFormatting.WHITE);
            case GRAY_ITEM_TEXT -> component.copy().withStyle(ChatFormatting.GRAY);
            case DISABLED -> component;
        };
    }

    @WrapOperation(
            method = "addProjectileTooltip",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;addDetailsToTooltip(Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/item/component/TooltipDisplay;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/TooltipFlag;Ljava/util/function/Consumer;)V"
            )
    )
    private static void TooltipTweaks$wrapLinesConsumer(ItemStack projectile, Item.TooltipContext context, TooltipDisplay display, @Nullable Player player, TooltipFlag flag, Consumer<Component> consumer, Operation<Void> original) {
        List<Component> lines = new ArrayList<>();
        original.call(projectile, context, display, player, flag, new TooltipLinesConsumer(lines, lines::add));
        lines.forEach(consumer);
    }
}