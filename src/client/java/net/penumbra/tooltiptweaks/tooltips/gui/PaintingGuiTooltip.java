package net.penumbra.tooltiptweaks.tooltips.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.penumbra.tooltiptweaks.TooltipTweaks;

import static net.minecraft.core.component.DataComponents.PAINTING_VARIANT;

public class PaintingGuiTooltip implements GuiTooltipProvider {

    private PaintingVariant variant;

    @Override
    public GuiTooltipProvider withStack(ItemStack stack) {
        PaintingGuiTooltip tooltip = new PaintingGuiTooltip();
        tooltip.variant = stack.get(PAINTING_VARIANT).value();

        return tooltip;
    }

    @Override
    public boolean canDisplay(ItemStack stack) {
        if (!config.displayPaintings || !stack.is(Items.PAINTING) || minecraft.level == null || !TooltipTweaks.shows(stack, PAINTING_VARIANT)) {
            return false;
        } else {
            Holder<PaintingVariant> holder = stack.get(PAINTING_VARIANT);
            return holder.isBound();
        }
    }

    @Override
    public int getWidth(Font font) {
        return (variant.width() * 16) + 6;
    }

    @Override
    public int getHeight(Font font) {
        return (variant.height() * 16) + 6;
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        Identifier assetId = Identifier.fromNamespaceAndPath(variant.assetId().getNamespace(), "textures/painting/" + variant.assetId().getPath() + ".png");
        graphics.blit(RenderPipelines.GUI_TEXTURED, assetId, x, y, 0, 0, variant.width() * 16, variant.height() * 16, variant.width() * 16, variant.height() * 16);
    }
}