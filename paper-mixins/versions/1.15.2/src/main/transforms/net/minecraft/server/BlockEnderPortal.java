package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockEnderPortal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.event.entity.EntityPortalEnterEvent;
        import org.bukkit.event.player.PlayerTeleportEvent;
        // CraftBukkit end
        """);
        source.replace("after BlockEnderPortal/a(IBlockData, World, BlockPosition, Entity)/call c", "after BlockEnderPortal/a(IBlockData, World, BlockPosition, Entity)/equal_to", """
                    // CraftBukkit start - Entity in portal
                    EntityPortalEnterEvent event = new EntityPortalEnterEvent(entity.getBukkitEntity(), new org.bukkit.Location(world.getWorld(), blockposition.getX(), blockposition.getY(), blockposition.getZ()));
                    world.getServer().getPluginManager().callEvent(event);

                    if (entity instanceof EntityPlayer) {
                        ((EntityPlayer) entity).a(world.worldProvider.getDimensionManager().getType() == DimensionManager.THE_END ? DimensionManager.OVERWORLD : DimensionManager.THE_END, PlayerTeleportEvent.TeleportCause.END_PORTAL);
                        return;
                    }
                    entity.a(world.worldProvider.getDimensionManager().getType() == DimensionManager.THE_END ? DimensionManager.OVERWORLD : DimensionManager.THE_END);
                    // CraftBukkit end
        """);
    }
}
