package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityEndGateway implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """
        // CraftBukkit start
        import org.bukkit.Bukkit;
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.entity.CraftPlayer;
        import org.bukkit.event.player.PlayerTeleportEvent;
        // CraftBukkit end
        """);
        source.replace("TileEntityEndGateway/a(Entity)/plus", """
                        // CraftBukkit start - Fire PlayerTeleportEvent
                        if (entity instanceof EntityPlayer) {
                            org.bukkit.craftbukkit.entity.CraftPlayer player = (CraftPlayer) entity.getBukkitEntity();
                            org.bukkit.Location location = new Location(world.getWorld(), (double) blockposition.getX() + 0.5D, (double) blockposition.getY() + 0.5D, (double) blockposition.getZ() + 0.5D);
                            location.setPitch(player.getLocation().getPitch());
                            location.setYaw(player.getLocation().getYaw());

                            PlayerTeleportEvent teleEvent = new com.destroystokyo.paper.event.player.PlayerTeleportEndGatewayEvent(player, player.getLocation(), location, new org.bukkit.craftbukkit.block.CraftEndGateway(MCUtil.toLocation(world, this.getPosition()).getBlock())); // Paper
                            Bukkit.getPluginManager().callEvent(teleEvent);
                            if (teleEvent.isCancelled()) {
                                return;
                            }

                            ((EntityPlayer) entity).playerConnection.teleport(teleEvent.getTo());
                            this.f(); // CraftBukkit - call at end of method
                            return;

                        }
                        // CraftBukkit end
                        // Paper start - EntityTeleportEndGatewayEvent - replicated from above
                        org.bukkit.craftbukkit.entity.CraftEntity bukkitEntity = entity.getBukkitEntity();
                        org.bukkit.Location location = new Location(world.getWorld(), (double) blockposition.getX() + 0.5D, (double) blockposition.getY() + 0.5D, (double) blockposition.getZ() + 0.5D);
                        location.setPitch(bukkitEntity.getLocation().getPitch());
                        location.setYaw(bukkitEntity.getLocation().getYaw());

                        com.destroystokyo.paper.event.entity.EntityTeleportEndGatewayEvent event = new com.destroystokyo.paper.event.entity.EntityTeleportEndGatewayEvent(bukkitEntity, bukkitEntity.getLocation(), location, new org.bukkit.craftbukkit.block.CraftEndGateway(MCUtil.toLocation(world, this.getPosition()).getBlock()));
                        if (!event.callEvent()) {
                            return;
                        }

                        entity.enderTeleportAndLoad(event.getTo().getX(), event.getTo().getY(), event.getTo().getZ());
                        // Paper end - EntityTeleportEndGatewayEvent
        """);
    }
}
