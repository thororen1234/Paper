package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WeightedPressurePlateBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WeightedPressurePlateBlock/getSignalStrength(Level, BlockPos)/call move", """
                // CraftBukkit start
                // int min = Math.min(getEntityCount(level, TOUCH_AABB.move(pos), Entity.class), this.maxWeight);
                int count = 0;
                for (Entity entity : getEntities(level, TOUCH_AABB.move(pos), Entity.class)) {
                    org.bukkit.event.Cancellable cancellable;

                    if (entity instanceof net.minecraft.world.entity.player.Player player) {
                        cancellable = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent(player, org.bukkit.event.block.Action.PHYSICAL, pos, null, null, null);
                    } else {
                        cancellable = new org.bukkit.event.entity.EntityInteractEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos));
                        level.getCraftServer().getPluginManager().callEvent((org.bukkit.event.entity.EntityInteractEvent) cancellable);
                    }

                    // We only want to block turning the plate on if all events are cancelled
                    if (!cancellable.isCancelled()) {
                        count++;
                    }
                }
                // CraftBukkit end
        """);
    }
}
