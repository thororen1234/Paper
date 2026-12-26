package io.papermc.paper.transforms.net.minecraft.world.item.consume_effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ApplyStatusEffectsConsumeEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ApplyStatusEffectsConsumeEffect/apply(Level, ItemStack, LivingEntity)", "after ApplyStatusEffectsConsumeEffect/apply(Level, ItemStack, LivingEntity)/level", """
            public boolean apply(Level level, ItemStack stack, LivingEntity entity, org.bukkit.event.entity.EntityPotionEffectEvent.Cause cause) { // CraftBukkit
        """);
        source.replace("ApplyStatusEffectsConsumeEffect/apply(Level, ItemStack, LivingEntity)/call addEffect", """
                        if (entity.addEffect(new MobEffectInstance(mobEffectInstance), cause)) { // CraftBukkit
        """);
    }
}
