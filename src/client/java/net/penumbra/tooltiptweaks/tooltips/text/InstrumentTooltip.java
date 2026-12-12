package net.penumbra.tooltiptweaks.tooltips.text;

import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import java.util.List;
import java.util.Set;

public class InstrumentTooltip implements TextTooltipProvider {

    @Override
    public void register(ItemStack stack, List<Component> lines) {
        if (stack.getItem() instanceof BlockItem blockItem && canDisplay()) {
            NoteBlockInstrument instrument = blockItem.getBlock().defaultBlockState().instrument();
            lines.add(getFormattedInstrumentComponent(stack, instrument).withStyle(ChatFormatting.GRAY));
        }
    }

    private MutableComponent getFormattedInstrumentComponent(ItemStack stack, NoteBlockInstrument instrument) {
        MutableComponent value = getInstrumentComponent(stack, instrument).copy();
        ChatFormatting color = getInstrumentColor(stack, instrument);

        return Component.translatable("tooltiptweaks.ui.instrument", value.withStyle(color));
    }

    private Component getInstrumentComponent(ItemStack stack, NoteBlockInstrument instrument) {
        return switch (instrument) {
            case ZOMBIE -> EntityType.ZOMBIE.getDescription();
            case SKELETON -> EntityType.SKELETON.getDescription();
            case CREEPER -> EntityType.CREEPER.getDescription();
            case DRAGON -> EntityType.ENDER_DRAGON.getDescription();
            case WITHER_SKELETON -> EntityType.WITHER_SKELETON.getDescription();
            case PIGLIN -> EntityType.PIGLIN.getDescription();
            case CUSTOM_HEAD -> Component.translatable("tooltiptweaks.ui.instrument." + (isSilentHead(stack, instrument) ? "none" : "custom_head"));
            default -> Component.translatable("tooltiptweaks.ui.instrument." + instrument.getSerializedName());
        };
    }

    private ChatFormatting getInstrumentColor(ItemStack stack, NoteBlockInstrument instrument) {
        if (instrument == NoteBlockInstrument.HARP || isSilentHead(stack, instrument)) {
            return ChatFormatting.GRAY;
        } else {
            return ChatFormatting.BLUE;
        }
    }

    private boolean isSilentHead(ItemStack stack, NoteBlockInstrument instrument) {
        return instrument == NoteBlockInstrument.CUSTOM_HEAD && !stack.has(DataComponents.NOTE_BLOCK_SOUND);
    }

    private boolean canDisplay() {
        return switch (config.instrumentDisplay) {
            case ENABLED -> true;
            case WHILE_CARRYING_NOTE_BLOCKS -> {
                LocalPlayer player = minecraft.player;
                yield player != null && player.getInventory().hasAnyOf(Set.of(Items.NOTE_BLOCK));
            }
            case DISABLED -> false;
        };
    }
}