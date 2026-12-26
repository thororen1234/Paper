package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityEndGateway implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access game", """
        import net.minecraft.server.MCUtil;
        """);
        source.insert("after access Logger", """

        // CraftBukkit start
        import net.minecraft.world.level.dimension.DimensionManager;
        import org.bukkit.Bukkit;
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.entity.CraftPlayer;
        import org.bukkit.event.player.PlayerTeleportEvent;
        // CraftBukkit end
        """);
        source.replace("before TileEntityEndGateway/tick()/call isEmpty", "after TileEntityEndGateway/tick()/call b", """
                    // Paper start
                    for (Entity entity : list) {
                        if (entity.canPortal()) {
                            this.b(entity);
                            break;
                        }
        """);
        source.insert("after TileEntityEndGateway/tick()/if [2/4]", """
                    // Paper end
        """);
        source.replace("TileEntityEndGateway/b(Entity)/equal_to", """
                    if (this.exitPortal == null && this.world.getTypeKey() == DimensionManager.THE_END) { // CraftBukkit - work in alternate worlds
        """);
        source.insert("before TileEntityEndGateway/b(Entity)/call resetPortalCooldown", """
                        // CraftBukkit start - Fire PlayerTeleportEvent
                        if (entity1 instanceof EntityPlayer) {
                            org.bukkit.craftbukkit.entity.CraftPlayer player = (CraftPlayer) entity1.getBukkitEntity();
                            org.bukkit.Location location = new Location(world.getWorld(), (double) blockposition.getX() + 0.5D, (double) blockposition.getY() + 0.5D, (double) blockposition.getZ() + 0.5D);
                            location.setPitch(player.getLocation().getPitch());
                            location.setYaw(player.getLocation().getYaw());

                            PlayerTeleportEvent teleEvent = new com.destroystokyo.paper.event.player.PlayerTeleportEndGatewayEvent(player, player.getLocation(), location, new org.bukkit.craftbukkit.block.CraftEndGateway(MCUtil.toLocation(world, this.getPosition()).getBlock())); // Paper
                            Bukkit.getPluginManager().callEvent(teleEvent);
                            if (teleEvent.isCancelled()) {
                                return;
                            }

                            entity1.resetPortalCooldown();
                            ((EntityPlayer) entity1).playerConnection.teleport(teleEvent.getTo());
                            this.h(); // CraftBukkit - call at end of method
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
                        // Paper end

        """);
        source.replace("TileEntityEndGateway/b(Entity)/plus", """
                        entity1.enderTeleportAndLoad(event.getTo().getX(), event.getTo().getY(), event.getTo().getZ()); // Paper
        """);
        source.replace("head TileEntityEndGateway/a(WorldServer, BlockPosition)", "tail TileEntityEndGateway/a(WorldServer, BlockPosition)", """
                WorldGenerator.END_GATEWAY.b(WorldGenEndGatewayConfiguration.a(this.getPosition(), false)).a(worldserver, worldserver.getChunkProvider().getChunkGenerator(), new Random(), blockposition); // CraftBukkit - decompile error
        """);
    }
}
