package net.penumbra.tooltiptweaks.config.options;

import dev.isxander.yacl3.api.NameableEnum;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public interface TranslatableEnum extends NameableEnum {

    String name();
    ChatFormatting getFormatting();

    @Override
    default Component getDisplayName() {
        return Component.translatable("tooltiptweaks.value." + name().toLowerCase(Locale.ROOT)).withStyle(getFormatting());
    }
}