package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EvokerFangs implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EvokerFangs/tick()/call discard", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("EvokerFangs/dealDamageTo(LivingEntity)/call hurt", """
                        entity.hurt(this.damageSources().magic().eventEntityDamager(this), 6.0F); // CraftBukkit
        """);
    }
}
