package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PressurePlateBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Level", """
        import net.minecraft.world.entity.player.Player;
        """);
        source.replace("before PressurePlateBlock/getSignalStrength(Level, BlockPos)/return", "tail PressurePlateBlock/getSignalStrength(Level, BlockPos)", """
                // CraftBukkit start - Call interact event when turning on a pressure plate
                for (Entity entity : getEntities(level, PressurePlateBlock.TOUCH_AABB.move(pos), clazz)) {
                    if (this.getSignalForState(level.getBlockState(pos)) == 0) {
                        org.bukkit.World bworld = level.getWorld();
                        org.bukkit.plugin.PluginManager manager = level.getCraftServer().getPluginManager();
                        org.bukkit.event.Cancellable cancellable;

                        if (entity instanceof Player) {
                            cancellable = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent((Player) entity, org.bukkit.event.block.Action.PHYSICAL, pos, null, null, null);
                        } else {
                            cancellable = new org.bukkit.event.entity.EntityInteractEvent(entity.getBukkitEntity(), bworld.getBlockAt(pos.getX(), pos.getY(), pos.getZ()));
                            manager.callEvent((org.bukkit.event.entity.EntityInteractEvent) cancellable);
                        }

                        // We only want to block turning the plate on if all events are cancelled
                        if (cancellable.isCancelled()) {
                            continue;
                        }
                    }

                    return 15;
                }

                return 0;
                // CraftBukkit end
        """);
    }
}
