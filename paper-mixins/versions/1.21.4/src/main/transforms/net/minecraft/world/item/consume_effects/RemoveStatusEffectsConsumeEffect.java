package io.papermc.paper.transforms.net.minecraft.world.item.consume_effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RemoveStatusEffectsConsumeEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head RemoveStatusEffectsConsumeEffect/apply(Level, ItemStack, LivingEntity)", "after RemoveStatusEffectsConsumeEffect/apply(Level, ItemStack, LivingEntity)/level", """
            public boolean apply(Level level, ItemStack stack, LivingEntity entity, org.bukkit.event.entity.EntityPotionEffectEvent.Cause cause) { // CraftBukkit
        """);
        source.replace("before RemoveStatusEffectsConsumeEffect/apply(Level, ItemStack, LivingEntity)/if", "after RemoveStatusEffectsConsumeEffect/apply(Level, ItemStack, LivingEntity)/use entity", """
                    if (entity.removeEffect(holder, cause)) { // CraftBukkit
        """);
    }
}
