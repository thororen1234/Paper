package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WeightedPressurePlateBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Level", """
        import net.minecraft.world.entity.player.Player;
        """);
        source.replace("WeightedPressurePlateBlock/getSignalStrength(Level, BlockPos)/min", """
                // CraftBukkit start
                // int min = Math.min(getEntityCount(level, TOUCH_AABB.move(pos), Entity.class), this.maxWeight);
                int min = 0;
                for (Entity entity : getEntities(level, WeightedPressurePlateBlock.TOUCH_AABB.move(pos), Entity.class)) {
                    org.bukkit.event.Cancellable cancellable;

                    if (entity instanceof Player) {
                        cancellable = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent((Player) entity, org.bukkit.event.block.Action.PHYSICAL, pos, null, null, null);
                    } else {
                        cancellable = new org.bukkit.event.entity.EntityInteractEvent(entity.getBukkitEntity(), level.getWorld().getBlockAt(pos.getX(), pos.getY(), pos.getZ()));
                        level.getCraftServer().getPluginManager().callEvent((org.bukkit.event.entity.EntityInteractEvent) cancellable);
                    }

                    // We only want to block turning the plate on if all events are cancelled
                    if (!cancellable.isCancelled()) {
                        min++;
                    }
                }

                min = Math.min(min, this.maxWeight);
                // CraftBukkit end
        """);
    }
}
