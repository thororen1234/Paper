package io.papermc.paper.transforms.net.minecraft.world.item.consume_effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ConsumeEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ConsumeEffect/apply(Level, ItemStack, LivingEntity)", """
            // CraftBukkit start
            default boolean apply(final Level level, final ItemStack stack, final LivingEntity user) {
                return this.apply(level, stack, user, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.UNKNOWN);
            }

            default boolean apply(Level level, ItemStack stack, LivingEntity user, org.bukkit.event.entity.EntityPotionEffectEvent.Cause cause) {
                return this.apply(level, stack, user);
            }
            // CraftBukkit end
        """);
    }
}
