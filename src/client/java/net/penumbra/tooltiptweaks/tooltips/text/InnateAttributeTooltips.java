package net.penumbra.tooltiptweaks.tooltips.text;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.penumbra.tooltiptweaks.config.TooltipTweaksConfig;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.jspecify.annotations.Nullable;

public class InnateAttributeTooltips {

    public static double addEnchantmentDamage(ItemStack stack, @Nullable Player player, double amount) {
        if (!TooltipTweaksConfig.getInstance().updateInnateAttributes) {
            return amount;
        } else {
            float baseDamage = player != null ? (float) player.getAttributeBaseValue(Attributes.ATTACK_DAMAGE) : 0.0F;
            float unenchantedDamage = baseDamage + (float) amount;

            MutableFloat damage = new MutableFloat(unenchantedDamage);
            RandomSource random = RandomSource.create();

            EnchantmentHelper.runIterationOnItem(stack, (enchantment, level) -> {
                for (ConditionalEffect<EnchantmentValueEffect> effect : enchantment.value().getEffects(EnchantmentEffectComponents.DAMAGE)) {
                    if (effect.requirements().isEmpty()) {
                        damage.setValue(effect.effect().process(level, random, damage.floatValue()));
                    }
                }
            });

            return amount + damage.floatValue() - unenchantedDamage;
        }
    }
}