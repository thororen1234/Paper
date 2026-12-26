package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SuspiciousStewItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SuspiciousStewItem/finishUsingItem(ItemStack, Level, LivingEntity)/effect", """
                listPotionEffects(itemStack, effect -> user.addEffect(effect.createEffectInstance(), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD)); // Paper - Add missing effect cause
        """);
    }
}
