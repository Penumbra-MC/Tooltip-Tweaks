package net.penumbra.tooltiptweaks.tooltips.text;

import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.penumbra.tooltiptweaks.config.options.InstrumentDisplay;

import java.util.List;
import java.util.Set;

public class InstrumentTooltip implements TextTooltipProvider {

    @Override
    public void register(ItemStack stack, List<Component> lines) {
        if (config.instrumentDisplay == InstrumentDisplay.DISABLED) return;

        if (config.instrumentDisplay == InstrumentDisplay.WHILE_CARRYING_NOTE_BLOCKS) {
            LocalPlayer player = minecraft.player;
            if (player == null) return;
            if (!player.getInventory().hasAnyOf(Set.of(Items.NOTE_BLOCK))) return;
        }

        if (stack.getItem() instanceof BlockItem blockItem) {
            NoteBlockInstrument instrument = blockItem.getBlock().defaultBlockState().instrument();
            Component value = switch (instrument) {
                case ZOMBIE -> EntityType.ZOMBIE.getDescription();
                case SKELETON -> EntityType.SKELETON.getDescription();
                case CREEPER -> EntityType.CREEPER.getDescription();
                case DRAGON -> EntityType.ENDER_DRAGON.getDescription();
                case WITHER_SKELETON -> EntityType.WITHER_SKELETON.getDescription();
                case PIGLIN -> EntityType.PIGLIN.getDescription();
                case CUSTOM_HEAD -> Component.translatable("tooltiptweaks.ui.instrument." + (stack.has(DataComponents.NOTE_BLOCK_SOUND) ? "custom_head" : "none"));
                default -> Component.translatable("tooltiptweaks.ui.instrument." + instrument.getSerializedName());
            };

            lines.add(Component.translatable("tooltiptweaks.ui.instrument", value).withStyle(ChatFormatting.GRAY));
        }
    }
}