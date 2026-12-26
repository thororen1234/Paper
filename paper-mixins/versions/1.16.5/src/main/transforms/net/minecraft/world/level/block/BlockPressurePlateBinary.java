package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPressurePlateBinary implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access phys", """

        import org.bukkit.event.entity.EntityInteractEvent; // CraftBukkit
        """);
        source.insert("after BlockPressurePlateBinary/b(World, BlockPosition)/entity", """
                        if (entity.isIgnoreBlockTrigger()) continue; // Paper - don't call event for ignored entities

                        // CraftBukkit start - Call interact event when turning on a pressure plate
                        if (this.getPower(world.getType(blockposition)) == 0) {
                            org.bukkit.World bworld = world.getWorld();
                            org.bukkit.plugin.PluginManager manager = world.getServer().getPluginManager();
                            org.bukkit.event.Cancellable cancellable;

                            if (entity instanceof EntityHuman) {
                                cancellable = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent((EntityHuman) entity, org.bukkit.event.block.Action.PHYSICAL, blockposition, null, null, null);
                            } else {
                                cancellable = new EntityInteractEvent(entity.getBukkitEntity(), bworld.getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()));
                                manager.callEvent((EntityInteractEvent) cancellable);
                            }

                            // We only want to block turning the plate on if all events are cancelled
                            if (cancellable.isCancelled()) {
                                continue;
                            }
                        }
                        // CraftBukkit end
        """);
    }
}
