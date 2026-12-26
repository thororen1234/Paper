package io.papermc.paper.transforms.net.minecraft.world.item.consume_effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClearAllStatusEffectsConsumeEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ClearAllStatusEffectsConsumeEffect/apply(Level, ItemStack, LivingEntity)", "tail ClearAllStatusEffectsConsumeEffect/apply(Level, ItemStack, LivingEntity)", """
            // CraftBukkit start
            public boolean apply(Level level, ItemStack stack, LivingEntity entity, org.bukkit.event.entity.EntityPotionEffectEvent.Cause cause) {
                return entity.removeAllEffects(cause);
                // CraftBukkit end
        """);
    }
}
