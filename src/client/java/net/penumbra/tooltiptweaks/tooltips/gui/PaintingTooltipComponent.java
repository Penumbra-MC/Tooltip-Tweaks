package net.penumbra.tooltiptweaks.tooltips.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Holder;
import net.minecraft.data.AtlasIds;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.penumbra.tooltiptweaks.TooltipTweaks;
import net.penumbra.tooltiptweaks.config.TooltipTweaksConfig;

import static net.minecraft.core.component.DataComponents.PAINTING_VARIANT;

public class PaintingTooltipComponent implements ClientTooltipComponent {

    private final PaintingVariant variant;

    public PaintingTooltipComponent(ItemStack stack) {
        this.variant = stack.get(PAINTING_VARIANT).value();
    }

    public static boolean canDisplay(ItemStack stack) {
        if (!TooltipTweaksConfig.getInstance().displayPaintings || !stack.is(Items.PAINTING) || Minecraft.getInstance().level == null || !TooltipTweaks.shows(stack, PAINTING_VARIANT)) {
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
        TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.PAINTINGS).getSprite(variant.assetId());
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, variant.width() * 16, variant.height() * 16);
    }
}