package net.penumbra.tooltiptweaks.tooltips.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.penumbra.tooltiptweaks.TooltipTweaks;
import net.penumbra.tooltiptweaks.config.TooltipTweaksConfig;
import net.penumbra.tooltiptweaks.config.options.IconLocation;
import net.penumbra.tooltiptweaks.config.options.NourishmentDisplay;
import net.penumbra.tooltiptweaks.config.options.NourishmentStyle;

import static net.penumbra.tooltiptweaks.config.options.NourishmentDisplay.NUTRITION_AND_SATURATION;
import static net.penumbra.tooltiptweaks.tooltips.TooltipTweaksComponents.CAKE_FOOD;

public class FoodGuiTooltip implements GuiTooltipProvider {

    private ItemStack stack;
    private FoodProperties component;

    private static final Identifier FOOD_HALF_TEXTURE = Identifier.withDefaultNamespace("hud/food_half");
    private static final Identifier FOOD_FULL_TEXTURE = Identifier.withDefaultNamespace("hud/food_full");

    private static final Identifier SATURATION_HALF_TEXTURE = TooltipTweaks.id("hud/saturation_half");
    private static final Identifier SATURATION_FULL_TEXTURE = TooltipTweaks.id("hud/saturation_full");

    private static final int MAX_ICONS = 10;

    @Override
    public GuiTooltipProvider withStack(ItemStack stack) {
        FoodGuiTooltip tooltip = new FoodGuiTooltip();
        tooltip.stack = stack;
        tooltip.component = stack.is(Items.CAKE) ? CAKE_FOOD : stack.get(DataComponents.FOOD);

        return tooltip;
    }

    @Override
    public boolean canDisplay(ItemStack stack) {
        if (TooltipTweaksConfig.getInstance().nourishmentStyle != NourishmentStyle.ICONS || displayIs(NourishmentDisplay.DISABLED) || !TooltipTweaks.displayShows(stack, DataComponents.FOOD)) {
            return false;
        } else {
            boolean isConsumableFood = stack.has(DataComponents.FOOD) && stack.has(DataComponents.CONSUMABLE);
            return isConsumableFood || stack.is(Items.CAKE);
        }
    }

    @Override
    public int getWidth(Font font) {
        int offset = iconsAt(IconLocation.BELOW) ? 0 : font.width(stack.getHoverName());
        int width = getNutrition() * 4;

        if (displayIs(NUTRITION_AND_SATURATION)) {
            width = Math.max(width, getSaturation() * 4);
        }

        return offset + Math.min(width, MAX_ICONS * 8) + 4;
    }

    @Override
    public int getHeight(Font font) {
        return iconsAt(IconLocation.BELOW) ? 12 : 0;
    }

    private int getNutrition() {
        return component.nutrition();
    }

    private int getSaturation() {
        return Math.round(component.saturation());
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        boolean isBeside = iconsAt(IconLocation.BESIDE);

        int xOffset = isBeside ? font.width(stack.getHoverName()) + 2 : 0;
        int yOffset = isBeside ? -12 : 0;

        int rx = x + xOffset;
        int ry = y + yOffset;

        for (int index = 0; index < MAX_ICONS; index++) {

            if (index * 2 + 1 < getNutrition()) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, FOOD_FULL_TEXTURE, rx + index * 8, ry, 9, 9);
            }

            if (index * 2 + 1 == getNutrition()) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, FOOD_HALF_TEXTURE, rx + index * 8, ry, 9, 9);
            }

            if (displayIs(NUTRITION_AND_SATURATION)) {
                if (index * 2 + 1 < getSaturation()) {
                    graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SATURATION_FULL_TEXTURE, rx + index * 8, ry, 9, 9);
                }

                if (index * 2 + 1 == getSaturation()) {
                    graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SATURATION_HALF_TEXTURE, rx + index * 8, ry, 9, 9);
                }
            }
        }
    }

    private static boolean displayIs(NourishmentDisplay nourishmentDisplay) {
        return TooltipTweaksConfig.getInstance().nourishmentDisplay == nourishmentDisplay;
    }

    private static boolean iconsAt(IconLocation location) {
        return TooltipTweaksConfig.getInstance().nourishmentIconLocation == location;
    }
}