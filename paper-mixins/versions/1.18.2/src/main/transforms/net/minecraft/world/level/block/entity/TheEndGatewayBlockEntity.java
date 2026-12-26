package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TheEndGatewayBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access game", """
        import net.minecraft.server.MCUtil;
        """);
        source.replace("TheEndGatewayBlockEntity/teleportTick(Level, BlockPos, BlockState, TheEndGatewayBlockEntity)/call get", """
                        // Paper start
                        for (Entity entity : list) {
                            if (entity.canChangeDimensions()) {
                                TheEndGatewayBlockEntity.teleportEntity(world, pos, state, entity, blockEntity);
                                break;
                            }
                        }
                        // Paper end
        """);
        source.replace("TheEndGatewayBlockEntity/teleportEntity(Level, BlockPos, BlockState, Entity, TheEndGatewayBlockEntity)/teleEvent", """
                            PlayerTeleportEvent teleEvent = new com.destroystokyo.paper.event.player.PlayerTeleportEndGatewayEvent(player, player.getLocation(), location, new org.bukkit.craftbukkit.block.CraftEndGateway(worldserver.getWorld(), blockEntity)); // Paper
        """);
        source.replace("after TheEndGatewayBlockEntity/teleportEntity(Level, BlockPos, BlockState, Entity, TheEndGatewayBlockEntity)/if [7/8]", "before TheEndGatewayBlockEntity/teleportEntity(Level, BlockPos, BlockState, Entity, TheEndGatewayBlockEntity)/expression_statement [19/21]", """
                        // CraftBukkit end
                        // Paper start - EntityTeleportEndGatewayEvent - replicated from above
                        org.bukkit.craftbukkit.entity.CraftEntity bukkitEntity = entity.getBukkitEntity();
                        org.bukkit.Location location = new Location(world.getWorld(), (double) blockposition1.getX() + 0.5D, (double) blockposition1.getY() + 0.5D, (double) blockposition1.getZ() + 0.5D);
                        location.setPitch(bukkitEntity.getLocation().getPitch());
                        location.setYaw(bukkitEntity.getLocation().getYaw());

                        com.destroystokyo.paper.event.entity.EntityTeleportEndGatewayEvent event = new com.destroystokyo.paper.event.entity.EntityTeleportEndGatewayEvent(bukkitEntity, bukkitEntity.getLocation(), location, new org.bukkit.craftbukkit.block.CraftEndGateway(world.getWorld(), blockEntity));
                        if (!event.callEvent()) {
                            return;
                        }
                        // Paper end

        """);
        source.replace("TheEndGatewayBlockEntity/teleportEntity(Level, BlockPos, BlockState, Entity, TheEndGatewayBlockEntity)/call teleportToWithTicket", """
                        entity1.teleportToWithTicket(event.getTo().getX(), event.getTo().getY(), event.getTo().getZ()); // Paper
        """);
    }
}
