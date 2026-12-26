package io.papermc.paper.transforms.net.minecraft.world.item.consume_effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClearAllStatusEffectsConsumeEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ClearAllStatusEffectsConsumeEffect/apply(Level, ItemStack, LivingEntity)/user", "after ClearAllStatusEffectsConsumeEffect/apply(Level, ItemStack, LivingEntity)/call removeAllEffects", """
            // CraftBukkit start
            public boolean apply(final Level level, final ItemStack stack, final LivingEntity user, org.bukkit.event.entity.EntityPotionEffectEvent.Cause cause) {
                return user.removeAllEffects(cause);
                // CraftBukkit end
        """);
    }
}
