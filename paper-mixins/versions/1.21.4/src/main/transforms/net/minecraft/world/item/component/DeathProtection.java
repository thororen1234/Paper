package io.papermc.paper.transforms.net.minecraft.world.item.component;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DeathProtection implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DeathProtection/applyEffects(ItemStack, LivingEntity)/use stack", """
                    consumeEffect.apply(entity.level(), stack, entity, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.TOTEM); // CraftBukkit
        """);
    }
}
