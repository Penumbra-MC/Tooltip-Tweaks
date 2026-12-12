package net.penumbra.tooltiptweaks.tooltips;

import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Consumer;

public record TooltipLinesConsumer(List<Component> lines, Consumer<Component> consumer) implements Consumer<Component> {

    @Override
    public void accept(Component line) {
        consumer.accept(line);
    }
}
