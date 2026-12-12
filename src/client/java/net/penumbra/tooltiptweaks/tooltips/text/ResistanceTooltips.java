package net.penumbra.tooltiptweaks.tooltips.text;

import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DamageResistant;
import net.penumbra.tooltiptweaks.TooltipTweaks;

import java.util.List;

public class ResistanceTooltips implements TextTooltipProvider {

    @Override
    public void register(ItemStack stack, List<Component> lines) {
        DamageResistant resistant = stack.get(DataComponents.DAMAGE_RESISTANT);

        if (config.displayDamageResistance && resistant != null && TooltipTweaks.displayShows(stack, DataComponents.DAMAGE_RESISTANT)) {
            lines.add(Component.translatable(getResistanceKey(resistant)).withStyle(ChatFormatting.BLUE));
        }

        if (TooltipTweaks.shows(stack, DataComponents.UNBREAKABLE)) {
            lines.add(Component.translatable("item.unbreakable").withStyle(ChatFormatting.BLUE));
        }
    }

    private String getResistanceKey(DamageResistant resistant) {
        return resistant.types().unwrapKey()
                .map(tag -> tag.location().toLanguageKey("tooltiptweaks.ui.damage_resistant"))
                .filter(I18n::exists)
                .orElse("tooltiptweaks.ui.damage_resistant");
    }
}
