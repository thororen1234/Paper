package io.papermc.paper.transforms.net.minecraft.world.item.consume_effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ConsumeEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("tail ConsumeEffect/apply(Level, ItemStack, LivingEntity)", "after ConsumeEffect/apply(Level, ItemStack, LivingEntity)", """
            // CraftBukkit start
            default boolean apply(Level level, ItemStack stack, LivingEntity entity) {
                return this.apply(level, stack, entity, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.UNKNOWN);
            }

            default boolean apply(Level level, ItemStack stack, LivingEntity entity, org.bukkit.event.entity.EntityPotionEffectEvent.Cause cause) {
                return this.apply(level, stack, entity);
            }
            // CraftBukkit end
        """);
    }
}
