package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SuspiciousStewItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after SuspiciousStewItem/finishUsingItem(ItemStack, Level, LivingEntity)/itemStack", "before SuspiciousStewItem/finishUsingItem(ItemStack, Level, LivingEntity)/return", """
                listPotionEffects(itemStack, effect -> user.addEffect(effect, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD)); // Paper
        """);
    }
}
