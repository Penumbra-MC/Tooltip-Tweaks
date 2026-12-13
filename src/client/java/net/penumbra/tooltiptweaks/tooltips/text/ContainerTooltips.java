package net.penumbra.tooltiptweaks.tooltips.text;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.penumbra.api.client.tooltip.TooltipLines;
import net.penumbra.tooltiptweaks.TooltipTweaks;
import net.penumbra.tooltiptweaks.config.options.ContainerShiftBehavior;
import net.penumbra.tooltiptweaks.config.options.ContainerStyle;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ContainerTooltips implements TextTooltipProvider {

    @Override
    public void register(ItemStack stack, List<Component> lines) {
        if (TooltipTweaks.shows(stack, DataComponents.CONTAINER) && hasContents(stack)) {
            boolean shiftOnly = config.containerShiftBehavior.equals(ContainerShiftBehavior.HIDE_UNTIL_SHIFT);
            TooltipLines.addOnShift(lines, shiftOnly, info -> addContentLines(stack, info));
        }
    }

    public static boolean showsContents() {
        return !config.containerShiftBehavior.equals(ContainerShiftBehavior.HIDE_UNTIL_SHIFT) || TooltipLines.isShiftDown();
    }

    public static ContainerStyle currentStyle() {
        return config.containerShiftBehavior.equals(ContainerShiftBehavior.INVENTORY_ON_SHIFT) && TooltipLines.isShiftDown() ? ContainerStyle.INVENTORY : config.containerStyle;
    }

    public static boolean replacesVanillaContents() {
        return !currentStyle().equals(ContainerStyle.VANILLA) || !showsContents();
    }

    private void addContentLines(ItemStack stack, List<Component> lines) {
        switch (currentStyle()) {
            case LIST_PER_ITEM -> addPerItemTooltips(stack, lines);
            case LIST_PER_STACK -> addPerStackTooltips(stack, lines);
        }
    }

    private void addPerItemTooltips(ItemStack stack, List<Component> lines) {
        Map<Component, Integer> itemCounts = new LinkedHashMap<>();

        for (ItemStack other : containerItems(stack)) {
            Component item = other.getItemName();
            int count = other.getCount();

            itemCounts.merge(item, count, Integer::sum);
        }

        List<Component> entries = new ArrayList<>();

        for (Map.Entry<Component, Integer> itemCount : itemCounts.entrySet()) {
            entries.add(createEntryLine(itemCount.getKey(), itemCount.getValue()));
        }

        addEntryLines(entries, lines);
    }

    private static boolean hasContents(ItemStack stack) {
        return stack.get(DataComponents.CONTAINER).nonEmptyItems().iterator().hasNext();
    }

    private static List<ItemStack> containerItems(ItemStack stack) {
        return stack.get(DataComponents.CONTAINER).nonEmptyItemCopyStream().toList();
    }

    private void addPerStackTooltips(ItemStack stack, List<Component> lines) {
        List<Component> entries = new ArrayList<>();

        for (ItemStack other : containerItems(stack)) {
            entries.add(createEntryLine(other.getHoverName(), other.getCount()));
        }

        addEntryLines(entries, lines);
    }

    private static Component createEntryLine(Component name, int count) {
        MutableComponent line = name.plainCopy().withStyle(ChatFormatting.GRAY);
        Component countText = Component.translatable("tooltiptweaks.ui.container.entry", count).withStyle(ChatFormatting.WHITE);

        return line.append(countText);
    }

    private static void addEntryLines(List<Component> entries, List<Component> lines) {
        int maxEntries = config.containerEntries;
        int moreEntries = entries.size() - maxEntries;

        entries.stream().limit(maxEntries).forEach(lines::add);

        if (moreEntries > 0) {
            lines.add(Component.translatable("tooltiptweaks.ui.container.more", moreEntries).withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY));
        }
    }
}