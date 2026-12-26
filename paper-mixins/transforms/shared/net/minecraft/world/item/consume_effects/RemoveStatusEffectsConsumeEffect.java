package io.papermc.paper.transforms.net.minecraft.world.item.consume_effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RemoveStatusEffectsConsumeEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("RemoveStatusEffectsConsumeEffect/apply(Level, ItemStack, LivingEntity)/user", """
            public boolean apply(final Level level, final ItemStack stack, final LivingEntity user, org.bukkit.event.entity.EntityPotionEffectEvent.Cause cause) { // CraftBukkit
        """);
        source.replace("RemoveStatusEffectsConsumeEffect/apply(Level, ItemStack, LivingEntity)/call removeEffect", """
                    if (user.removeEffect(effect, cause)) { // CraftBukkit
        """);
    }
}
