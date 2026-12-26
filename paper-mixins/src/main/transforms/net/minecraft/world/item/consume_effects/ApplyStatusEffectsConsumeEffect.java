package io.papermc.paper.transforms.net.minecraft.world.item.consume_effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ApplyStatusEffectsConsumeEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ApplyStatusEffectsConsumeEffect/apply(Level, ItemStack, LivingEntity)/user", """
            public boolean apply(final Level level, final ItemStack stack, final LivingEntity user, final org.bukkit.event.entity.EntityPotionEffectEvent.Cause cause) { // CraftBukkit
        """);
        source.replace("ApplyStatusEffectsConsumeEffect/apply(Level, ItemStack, LivingEntity)/call addEffect", """
                    if (user.addEffect(new MobEffectInstance(effect), cause)) { // CraftBukkit
        """);
    }
}
