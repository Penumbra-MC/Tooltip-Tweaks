package net.penumbra.tooltiptweaks.tooltips.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.penumbra.tooltiptweaks.TooltipTweaks;
import net.penumbra.tooltiptweaks.config.TooltipTweaksConfig;
import org.jetbrains.annotations.Nullable;

public class MapGuiTooltip implements GuiTooltipProvider {

    private final MapRenderState mapRenderState = new MapRenderState();

    private MapId mapId;

    @Nullable
    private MapItemSavedData getMapItemSavedData() {
        ClientLevel level = Minecraft.getInstance().level;
        return level != null ? MapItem.getSavedData(mapId, level) : null;
    }

    @Override
    public GuiTooltipProvider withStack(ItemStack stack) {
        MapGuiTooltip tooltip = new MapGuiTooltip();
        tooltip.mapId = stack.get(DataComponents.MAP_ID);

        return tooltip;
    }

    @Override
    public boolean canDisplay(ItemStack stack) {
        return TooltipTweaks.shows(stack, DataComponents.MAP_ID) && TooltipTweaksConfig.getInstance().displayMaps;
    }

    @Override
    public int getWidth(Font font) {
        return getMapItemSavedData() != null ? 66 : 0;
    }

    @Override
    public int getHeight(Font font) {
        return getMapItemSavedData() != null ? 69 : 0;
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        if (getMapItemSavedData() == null) return;

        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace("container/cartography_table/map"), x, y, 66, 66);
        extractMap(graphics, mapId, getMapItemSavedData(), x + 4, y + 4, 0.45F);
    }

    private void extractMap(GuiGraphicsExtractor guiGraphics, MapId mapId, MapItemSavedData mapItemSavedData, int i, int j, float f) {
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(i, j);
        guiGraphics.pose().scale(f, f);
        Minecraft.getInstance().getMapRenderer().extractRenderState(mapId, mapItemSavedData, mapRenderState);
        guiGraphics.map(mapRenderState);
        guiGraphics.pose().popMatrix();
    }
}