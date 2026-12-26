package io.papermc.paper.transforms.net.minecraft.world.item.enchantment.effects;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Ignite implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Ignite/apply(ServerLevel, int, EnchantedItemInUse, Entity, Vec3)/call calculate", """
                // CraftBukkit start - Call a combust event when somebody hits with a fire enchanted item
                org.bukkit.event.entity.EntityCombustEvent entityCombustEvent;
                if (item.owner() != null) {
                    entityCombustEvent = new org.bukkit.event.entity.EntityCombustByEntityEvent(item.owner().getBukkitEntity(), entity.getBukkitEntity(), this.duration.calculate(enchantmentLevel));
                } else {
                    entityCombustEvent = new org.bukkit.event.entity.EntityCombustEvent(entity.getBukkitEntity(), this.duration.calculate(enchantmentLevel));
                }

                org.bukkit.Bukkit.getPluginManager().callEvent(entityCombustEvent);
                if (entityCombustEvent.isCancelled()) {
                    return;
                }

                entity.igniteForSeconds(entityCombustEvent.getDuration(), false);
                // CraftBukkit end
        """);
    }
}
