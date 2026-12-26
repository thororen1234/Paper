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
        source.insert("after TileEntityEndGateway/a(Entity)/call k", """

                        // CraftBukkit start - Fire PlayerTeleportEvent
                        if (entity instanceof EntityPlayer) {
                            org.bukkit.craftbukkit.entity.CraftPlayer player = (CraftPlayer) entity.getBukkitEntity();
                            org.bukkit.Location location = new Location(world.getWorld(), (double) blockposition.getX() + 0.5D, (double) blockposition.getY() + 0.5D, (double) blockposition.getZ() + 0.5D);
                            location.setPitch(player.getLocation().getPitch());
                            location.setYaw(player.getLocation().getYaw());

                            PlayerTeleportEvent teleEvent = new PlayerTeleportEvent(player, player.getLocation(), location, PlayerTeleportEvent.TeleportCause.END_GATEWAY);
                            Bukkit.getPluginManager().callEvent(teleEvent);
                            if (teleEvent.isCancelled()) {
                                return;
                            }

                            ((EntityPlayer) entity).playerConnection.teleport(teleEvent.getTo());
                            this.i();
                            return;

                        }
                        // CraftBukkit end
        """);
    }
}
