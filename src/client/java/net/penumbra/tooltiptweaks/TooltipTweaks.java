package net.penumbra.tooltiptweaks;

import com.google.common.reflect.Reflection;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TooltipDisplay;
import net.penumbra.api.client.tooltip.AttributeTooltips;
import net.penumbra.api.client.tooltip.TooltipImages;
import net.penumbra.api.client.tooltip.TooltipLines;
import net.penumbra.api.client.tooltip.TooltipPosition;
import net.penumbra.tooltiptweaks.config.TooltipTweaksConfig;
import net.penumbra.tooltiptweaks.config.options.DurabilityStyle;
import net.penumbra.tooltiptweaks.tooltips.gui.ContainerTooltipComponent;
import net.penumbra.tooltiptweaks.tooltips.gui.FoodTooltipComponent;
import net.penumbra.tooltiptweaks.tooltips.gui.MapTooltipComponent;
import net.penumbra.tooltiptweaks.tooltips.gui.PaintingTooltipComponent;
import net.penumbra.tooltiptweaks.tooltips.text.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

public class TooltipTweaks implements ClientModInitializer {

    public static final String MOD_ID = "tooltiptweaks";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final DecimalFormatSymbols DECIMAL_FORMAT_SYMBOLS = DecimalFormatSymbols.getInstance(Locale.ROOT);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static boolean isCreative() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.hasInfiniteMaterials();
    }

    public static boolean shows(ItemStack stack, DataComponentType<?> component) {
        return stack.has(component) && displayShows(stack, component);
    }

    public static boolean displayShows(ItemStack stack, DataComponentType<?> component) {
        TooltipDisplay display = stack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
        return display.shows(component);
    }

    @Override
    public void onInitializeClient() {
        Reflection.initialize(TooltipTweaksConfig.class);

        registerTooltipLines();
        registerTooltipImages();

        AttributeTooltips.modifier(Item.BASE_ATTACK_DAMAGE_ID).modifyAmount(InnateAttributeTooltips::addEnchantmentDamage).register();
    }

    private static void registerTooltipLines() {
        TooltipLines.register(TooltipPosition.AFTER_NAME, (stack, _, _, lines) -> {
            new DurabilityTooltips().register(stack, lines);
            new ResistanceTooltips().register(stack, lines);
            new RepairCostTooltip().register(stack, lines);
        });

        TooltipLines.register(TooltipPosition.AFTER_HOVER_TEXT, (stack, _, _, lines) -> {
            new NutritionTooltips().register(stack, lines);
            new StatusEffectTooltips().register(stack, lines);

            new AxolotlVariantTooltip().register(stack, lines);
            new ClockTooltips().register(stack, lines);
            new CompassTooltips().register(stack, lines);
            new ContainerTooltips().register(stack, lines);
        });

        TooltipLines.register(TooltipPosition.BEFORE_ADVANCED_DETAILS, (stack, _, _, lines) -> {
            new InstrumentTooltip().register(stack, lines);
        });

        TooltipLines.registerBefore(DataComponents.TRIM, (_, _, _, lines) -> EnchantmentTooltips.addTrimSpacer(lines));
        TooltipLines.registerBefore(DataComponents.STORED_ENCHANTMENTS, (_, _, _, lines) -> EnchantmentTooltips.addEnchantmentsHeader(lines));
        TooltipLines.registerBefore(DataComponents.ENCHANTMENTS, (_, _, _, lines) -> EnchantmentTooltips.addEnchantmentsHeader(lines));

        TooltipLines.hide(DataComponents.CONTAINER, _ -> ContainerTooltips.replacesVanillaContents());
        TooltipLines.hide(DataComponents.UNBREAKABLE, _ -> true);
        TooltipLines.hide(DataComponents.DAMAGE, _ -> !TooltipTweaksConfig.getInstance().durabilityStyle.equals(DurabilityStyle.DISABLED));

        for (DataComponentType<?> type : List.of(DataComponents.POTION_CONTENTS, DataComponents.OMINOUS_BOTTLE_AMPLIFIER, DataComponents.SUSPICIOUS_STEW_EFFECTS)) {
            TooltipLines.hide(type, stack -> StatusEffectTooltips.replacesVanillaEffects(stack, type));
        }
    }

    private static void registerTooltipImages() {
        TooltipImages.register(ContainerTooltipComponent::canDisplay, ContainerTooltipComponent::new);
        TooltipImages.register(FoodTooltipComponent::canDisplay, FoodTooltipComponent::new);
        TooltipImages.register(MapTooltipComponent::canDisplay, MapTooltipComponent::new);
        TooltipImages.register(PaintingTooltipComponent::canDisplay, PaintingTooltipComponent::new);
    }
}