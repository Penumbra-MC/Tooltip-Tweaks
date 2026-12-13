package net.penumbra.tooltiptweaks.tooltips.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.penumbra.tooltiptweaks.TooltipTweaks;
import net.penumbra.tooltiptweaks.config.options.ContainerStyle;
import net.penumbra.tooltiptweaks.tooltips.text.ContainerTooltips;

import java.util.List;

public class ContainerGuiTooltip implements GuiTooltipProvider {

    private ItemContainerContents component;

    @Override
    public GuiTooltipProvider withStack(ItemStack stack) {
        ContainerGuiTooltip tooltip = new ContainerGuiTooltip();
        tooltip.component = stack.get(DataComponents.CONTAINER);

        return tooltip;
    }

    @Override
    public boolean canDisplay(ItemStack stack) {
        return ContainerTooltips.currentStyle().equals(ContainerStyle.INVENTORY) && TooltipTweaks.shows(stack, DataComponents.CONTAINER) && ContainerTooltips.showsContents();
    }

    private boolean isEmpty() {
        return !component.nonEmptyItems().iterator().hasNext();
    }

    private int getRowCount() {
        int rows = Mth.positiveCeilDiv((int) component.allItemsCopyStream().count(), 9);
        return Math.clamp(rows, 3, 6);
    }

    @Override
    public int getHeight(Font font) {
        return isEmpty() ? 0 : getRowCount() * 18 + 5;
    }

    @Override
    public int getWidth(Font font) {
        return isEmpty() ? 0 : 164;
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        if (!isEmpty()) {
            int rows = getRowCount();
            Identifier texture = TooltipTweaks.id("textures/gui/container.png");

            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, 164, 1, 256, 128);

            for (int i = 0; i < rows; i++) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y + 1 + i * 18, 0, 1, 164, 18, 256, 128);
            }

            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y + 1 + rows * 18, 0, 55, 164, 2, 256, 128);

            int xOffset = 2;
            int yOffset = -16;

            List<ItemStack> list = component.allItemsCopyStream().limit(rows * 9).toList();

            for (int i = 0; i < list.size(); i++) {
                ItemStack stack = list.get(i);
                xOffset += 18;

                if (i % 9 == 0) {
                    xOffset = 2;
                    yOffset += 18;
                }

                graphics.item(stack, x + xOffset, y + yOffset);
                graphics.itemDecorations(font, stack, x + xOffset, y + yOffset);
            }
        }
    }
}