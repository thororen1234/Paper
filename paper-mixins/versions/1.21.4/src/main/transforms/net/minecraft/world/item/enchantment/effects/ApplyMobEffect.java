package io.papermc.paper.transforms.net.minecraft.world.item.enchantment.effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ApplyMobEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ApplyMobEffect/apply(ServerLevel, int, EnchantedItemInUse, Entity, Vec3)/use max", """
                        livingEntity.addEffect(new MobEffectInstance(randomElement.get(), rounded, max), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
    }
}
