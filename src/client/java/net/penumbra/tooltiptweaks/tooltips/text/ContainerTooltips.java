package net.penumbra.tooltiptweaks.tooltips.text;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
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
        if (TooltipTweaks.shows(stack, DataComponents.CONTAINER)) {
            if (showsContents()) {
                switch (currentStyle()) {
                    case LIST_PER_ITEM -> addPerItemTooltips(stack, lines);
                    case LIST_PER_STACK -> addPerStackTooltips(stack, lines);
                }
            } else if (!containerItems(stack).isEmpty()) {
                lines.add(Component.translatable("tooltiptweaks.ui.unshifted").withStyle(ChatFormatting.GRAY));
            }
        }
    }

    public static boolean showsContents() {
        return !config.containerShiftBehavior.equals(ContainerShiftBehavior.HIDE_UNTIL_SHIFT) || minecraft.hasShiftDown();
    }

    public static ContainerStyle currentStyle() {
        return config.containerShiftBehavior.equals(ContainerShiftBehavior.INVENTORY_ON_SHIFT) && minecraft.hasShiftDown() ? ContainerStyle.INVENTORY : config.containerStyle;
    }

    private void addPerItemTooltips(ItemStack stack, List<Component> lines) {
        Map<Component, Integer> itemCounts = new LinkedHashMap<>();

        // Collect container items in itemCounts
        for (ItemStack other : containerItems(stack)) {
            Component item = other.getItemName();
            int count = other.getCount();

            itemCounts.merge(item, count, Integer::sum);
        }

        List<Component> entries = new ArrayList<>();

        // Add line for each item and count
        for (Map.Entry<Component, Integer> itemCount : itemCounts.entrySet()) {
            entries.add(createEntryLine(itemCount.getKey(), itemCount.getValue()));
        }

        addEntryLines(entries, lines);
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