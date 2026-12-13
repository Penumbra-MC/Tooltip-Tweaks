package net.penumbra.tooltiptweaks.tooltips.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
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
import org.jspecify.annotations.Nullable;

public class MapTooltipComponent implements ClientTooltipComponent {

    private final MapRenderState mapRenderState = new MapRenderState();

    private final MapId mapId;

    public MapTooltipComponent(ItemStack stack) {
        this.mapId = stack.get(DataComponents.MAP_ID);
    }

    public static boolean canDisplay(ItemStack stack) {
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
        MapItemSavedData data = getMapItemSavedData();

        if (data == null) return;

        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace("container/cartography_table/map"), x, y, 66, 66);
        extractMap(graphics, data, x + 4, y + 4, 0.45F);
    }

    @Nullable
    private MapItemSavedData getMapItemSavedData() {
        ClientLevel level = Minecraft.getInstance().level;
        return level != null ? MapItem.getSavedData(mapId, level) : null;
    }

    private void extractMap(GuiGraphicsExtractor graphics, MapItemSavedData data, int x, int y, float scale) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        Minecraft.getInstance().getMapRenderer().extractRenderState(mapId, data, mapRenderState);
        graphics.map(mapRenderState);
        graphics.pose().popMatrix();
    }
}