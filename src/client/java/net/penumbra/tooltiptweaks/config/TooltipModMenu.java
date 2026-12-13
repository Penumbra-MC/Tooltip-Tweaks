package net.penumbra.tooltiptweaks.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.ControllerBuilder;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import dev.isxander.yacl3.config.v2.api.ConfigField;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.penumbra.tooltiptweaks.config.options.*;

import java.util.Arrays;
import java.util.function.Function;

import static net.penumbra.tooltiptweaks.TooltipTweaks.id;

public class TooltipModMenu implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return TooltipModMenu::buildMenu;
    }

    public static Screen buildMenu(Screen parent) {
        return YetAnotherConfigLib.create(TooltipTweaksConfig.HANDLER, TooltipModMenu::menuBuilder).generateScreen(parent);
    }

    private static YetAnotherConfigLib.Builder menuBuilder(TooltipTweaksConfig defaults, TooltipTweaksConfig config, YetAnotherConfigLib.Builder builder) {
        return builder
                .title(Component.translatable("tooltiptweaks.menu"))

                .category(toolsCategory())
                .category(consumablesCategory());
    }

    private static ConfigCategory toolsCategory() {
        Option<?> clockDisplayTime = enumOption("clock_time_display", "clockTimeDisplay");
        Option<?> displayDayNumber = booleanOption("day_number", "displayDayNumber");
        Option<?> displayYearNumber = booleanOption("year_number", "displayYearNumber");
        Option<?> displayMoonPhase = booleanOption("moon_phase", "displayMoonPhase");

        Option<?> containerDisplayStyle = enumOption("container_display_style", "containerStyle");
        Option<?> containerMaximumListLength = integerOption("container_entries", "containerEntries", 1, 27, ContainerStyle.LIST_PER_ITEM, ContainerStyle.LIST_PER_STACK);
        Option<?> containerShiftBehavior = enumOption("container_shift_behavior", "containerShiftBehavior", ContainerShiftBehavior.HIDE_UNTIL_SHIFT, ContainerShiftBehavior.INVENTORY_ON_SHIFT, ContainerStyle.INVENTORY);
        Option<?> displayMaps = booleanOption("display_maps", "displayMaps");

        Option<?> durabilityDisplayStyle = enumOption("durability_display_style", "durabilityStyle");
        Option<?> durabilityTextColor = enumOption("durability_text_color", "durabilityTextColor");
        Option<?> durabilityDigitCount = integerOption("percentage_digits", "percentageDigits", 0, 4, DurabilityStyle.PERCENTAGE);
        Option<?> durabilityDisplayUsesLeft = booleanOption("display_uses_left", "displayUsesLeft");

        Option<?> displayCompassCoordinates = booleanOption("display_compass_coordinates", "displayCompassCoordinates");
        Option<?> displayCompassDistance = booleanOption("display_compass_distance", "displayCompassDistance");
        Option<?> displayCompassDimension = booleanOption("display_compass_dimension", "displayCompassDimension");
        Option<?> displayCompassInfoOnShift = booleanOption("display_compass_info_on_shift", "displayCompassInfoOnShift");

        Option<?> displayAxolotlVariants = booleanOption("display_axolotl_variants", "displayAxolotlVariants");
        Option<?> displayInstrumentType = enumOption("display_instrument", "instrumentDisplay");
        Option<?> displayPaintings = booleanOption("display_paintings", "displayPaintings");

        Option<?> displayRepairCost = enumOption("display_repair_cost", "repairCostDisplay", RepairCostDisplay.ON_RELEVANT_MENUS);
        Option<?> displayDamageResistance = booleanOption("display_damage_resistance", "displayDamageResistance");
        Option<?> updateCrossbowTooltips = enumOption("update_crossbow_tooltips", "crossbowDisplay");
        Option<?> updateEnchantmentTooltips = booleanOption("update_enchantment_tooltips", "updateEnchantmentTooltips");
        Option<?> updateInnateAttributes = booleanOption("update_innate_attributes", "updateInnateAttributes");
        Option<?> updateTippedArrowTooltips = booleanOption("update_tipped_arrow_tooltips", "updateTippedArrowTooltips");

        return ConfigCategory.createBuilder()
                .name(Component.translatable("tooltiptweaks.category.general"))

                .group(OptionGroup.createBuilder()
                        .name(Component.translatable("tooltiptweaks.group.tools"))

                        .option(durabilityDisplayStyle)
                        .option(durabilityTextColor)
                        .option(durabilityDigitCount)
                        .option(durabilityDisplayUsesLeft)
                        .option(displayRepairCost)
                        .option(displayDamageResistance)
                        .option(updateCrossbowTooltips)
                        .option(updateEnchantmentTooltips)
                        .option(updateInnateAttributes)
                        .option(updateTippedArrowTooltips)

                        .build())

                .group(OptionGroup.createBuilder()
                        .name(Component.translatable("tooltiptweaks.group.informational_tools"))

                        .option(clockDisplayTime)
                        .option(displayDayNumber)
                        .option(displayYearNumber)
                        .option(displayMoonPhase)
                        .option(displayCompassCoordinates)
                        .option(displayCompassDistance)
                        .option(displayCompassDimension)
                        .option(displayCompassInfoOnShift)
                        .option(containerDisplayStyle)
                        .option(containerMaximumListLength)
                        .option(containerShiftBehavior)
                        .option(displayMaps)

                        .build())

                .group(OptionGroup.createBuilder()
                        .name(Component.translatable("tooltiptweaks.group.other_items"))

                        .option(displayAxolotlVariants)
                        .option(displayInstrumentType)
                        .option(displayPaintings)

                        .build())
                .build();
    }

    private static ConfigCategory consumablesCategory() {
        Option<?> nourishmentStyle = enumOption("nourishment_style", "nourishmentStyle");
        Option<?> nourishmentIconLocation = enumOption("nourishment_icon_location", "nourishmentIconLocation", NourishmentStyle.ICONS);
        Option<?> nourishmentDisplay = enumOption("nourishment_display", "nourishmentDisplay");
        Option<?> foodEffectDisplay = enumOption("food_effect_display", "foodEffectDisplay");
        Option<?> stewEffectDisplay = enumOption("stew_effect_display", "stewEffectDisplay");
        Option<?> modifierDisplay = enumOption("modifier_display", "modifierDisplay");
        Option<?> otherEffectDisplay = enumOption("other_effect_display", "otherEffectDisplay");

        Option<?> updatePotionTooltips = booleanOption("update_potion_tooltips", "updatePotionTooltips");

        return ConfigCategory.createBuilder()
                .name(Component.translatable("tooltiptweaks.category.consumables"))
                .group(OptionGroup.createBuilder()
                        .name(Component.translatable("tooltiptweaks.group.food"))

                        .option(nourishmentStyle)
                        .option(nourishmentIconLocation)
                        .option(nourishmentDisplay)
                        .option(foodEffectDisplay)
                        .option(stewEffectDisplay)
                        .option(modifierDisplay)
                        .option(otherEffectDisplay)

                        .build())
                .group(OptionGroup.createBuilder()
                        .name(Component.translatable("tooltiptweaks.group.other_consumables"))

                        .option(updatePotionTooltips)

                        .build())
                .build();
    }

    private static Option<Boolean> booleanOption(String name, String fieldName) {
        return create(name, field(fieldName), TickBoxControllerBuilder::create);
    }

    private static <E extends Enum<E>> Option<E> enumOption(String name, String fieldName, TranslatableEnum... references) {
        ConfigField<E> field = field(fieldName);
        return create(name, field, option -> EnumControllerBuilder.create(option).enumClass(field.access().typeClass()), references);
    }

    private static Option<Integer> integerOption(String name, String fieldName, int min, int max, TranslatableEnum... references) {
        return create(name, field(fieldName), option -> IntegerSliderControllerBuilder.create(option).range(min, max).step(1), references);
    }

    @SuppressWarnings("unchecked")
    private static <T> ConfigField<T> field(String fieldName) {
        return (ConfigField<T>) Arrays.stream(TooltipTweaksConfig.HANDLER.fields())
                .filter(field -> field.access().name().equals(fieldName))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No config field " + fieldName));
    }

    private static <T> Option<T> create(String name, ConfigField<T> field, Function<Option<T>, ControllerBuilder<T>> controller, TranslatableEnum... references) {
        Object[] referenceNames = Arrays.stream(references).map(TranslatableEnum::getDisplayName).toArray();

        return Option.<T>createBuilder()
                .name(Component.translatable("tooltiptweaks.option." + name))
                .binding(field.defaultAccess().get(), () -> field.access().get(), value -> field.access().set(value))
                .description(OptionDescription.createBuilder()
                        .text(Component.translatable("tooltiptweaks.option." + name + ".desc", referenceNames))
                        .webpImage(id("textures/gui/previews/" + name + ".webp"))
                        .build())
                .controller(controller)
                .build();
    }
}