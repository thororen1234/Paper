package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityEvokerFangs implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntityEvokerFangs/c(EntityLiving)/equal_to", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.entityDamage = this; // CraftBukkit
        """);
        source.insert("after EntityEvokerFangs/c(EntityLiving)/access MAGIC", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.entityDamage = null; // CraftBukkit
        """);
    }
}
