package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SuspiciousStewItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after SuspiciousStewItem/finishUsingItem(ItemStack, Level, LivingEntity)/entry", "after SuspiciousStewItem/finishUsingItem(ItemStack, Level, LivingEntity)/call addEffect", """
                    user.addEffect(entry.createEffectInstance(), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD); // Paper - Add missing effect cause
        """);
    }
}
