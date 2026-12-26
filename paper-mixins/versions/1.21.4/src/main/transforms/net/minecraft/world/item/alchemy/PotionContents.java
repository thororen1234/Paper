package io.papermc.paper.transforms.net.minecraft.world.item.alchemy;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PotionContents implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PotionContents/applyToLivingEntity(LivingEntity)/call addEffect", """
                            entity.addEffect(mobEffectInstance, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.POTION_DRINK); // CraftBukkit
        """);
    }
}
