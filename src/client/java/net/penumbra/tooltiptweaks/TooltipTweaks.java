package net.penumbra.tooltiptweaks;

import com.google.common.reflect.Reflection;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TooltipDisplay;
import net.penumbra.tooltiptweaks.config.TooltipTweaksConfig;
import net.penumbra.tooltiptweaks.tooltips.ConvertibleTooltipData;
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

    public static boolean creative() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        if (player == null) {
            return false;
        } else {
            return player.hasInfiniteMaterials();
        }
    }

    public static boolean shows(ItemStack stack, DataComponentType<?> component) {
        return stack.has(component) && displayShows(stack, component);
    }

    public static boolean displayShows(ItemStack stack, DataComponentType<?> component) {
        TooltipDisplay display = stack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
        return display.shows(component);
    }

    public static void appendBeforeHoverText(ItemStack stack, List<Component> lines) {
        new DurabilityTooltips().register(stack, lines);
        new ResistanceTooltips().register(stack, lines);
        new RepairCostTooltip().register(stack, lines);
    }

    public static void appendAfterHoverText(ItemStack stack, List<Component> lines) {
        new NutritionTooltips().register(stack, lines);
        new StatusEffectTooltips().register(stack, lines);

        new AxolotlVariantTooltip().register(stack, lines);
        new ClockTooltips().register(stack, lines);
        new CompassTooltips().register(stack, lines);
        new ContainerTooltips().register(stack, lines);
    }

    public static void appendBeforeAdvancedDetails(ItemStack stack, List<Component> lines) {
        new InstrumentTooltip().register(stack, lines);
    }

    @Override
    public void onInitializeClient() {
        Reflection.initialize(TooltipTweaksConfig.class);
        ClientTooltipComponentCallback.EVENT.register(data -> data instanceof ConvertibleTooltipData convertible ? convertible.getComponent() : null);
    }
}