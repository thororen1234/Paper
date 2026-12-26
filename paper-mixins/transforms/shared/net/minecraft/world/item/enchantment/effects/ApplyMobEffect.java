package io.papermc.paper.transforms.net.minecraft.world.item.enchantment.effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ApplyMobEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ApplyMobEffect/apply(ServerLevel, int, EnchantedItemInUse, Entity, Vec3)/call get", """
                        living.addEffect(new MobEffectInstance(selected.get(), ticks, amplifier), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
    }
}
