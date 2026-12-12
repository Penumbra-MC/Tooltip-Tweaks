package net.penumbra.tooltiptweaks.tooltips;

import net.penumbra.tooltiptweaks.tooltips.gui.ContainerGuiTooltip;
import net.penumbra.tooltiptweaks.tooltips.gui.FoodGuiTooltip;
import net.penumbra.tooltiptweaks.tooltips.gui.MapGuiTooltip;
import net.penumbra.tooltiptweaks.tooltips.gui.PaintingGuiTooltip;

import java.util.List;

public class ConvertibleTooltips {

    public static final List<ConvertibleTooltipData> ALL = List.of(
        new ContainerGuiTooltip(),
        new FoodGuiTooltip(),
        new MapGuiTooltip(),
        new PaintingGuiTooltip()
    );
}