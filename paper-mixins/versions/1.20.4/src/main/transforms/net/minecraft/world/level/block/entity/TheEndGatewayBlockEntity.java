package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TheEndGatewayBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after TheEndGatewayBlockEntity/teleportEntity(Level, BlockPos, BlockState, Entity, TheEndGatewayBlockEntity)/player", "after TheEndGatewayBlockEntity/teleportEntity(Level, BlockPos, BlockState, Entity, TheEndGatewayBlockEntity)/location", """
                            org.bukkit.Location location = CraftLocation.toBukkit(blockposition1, world.getWorld()).add(0.5D, 0, 0.5D); // Paper - use the right Y offset
        """);
        source.replace("before TheEndGatewayBlockEntity/teleportEntity(Level, BlockPos, BlockState, Entity, TheEndGatewayBlockEntity)/new PlayerTeleportEvent", "before TheEndGatewayBlockEntity/teleportEntity(Level, BlockPos, BlockState, Entity, TheEndGatewayBlockEntity)/call callEvent", """
                            PlayerTeleportEvent teleEvent = new com.destroystokyo.paper.event.player.PlayerTeleportEndGatewayEvent(player, player.getLocation(), location, new org.bukkit.craftbukkit.block.CraftEndGateway(worldserver.getWorld(), blockEntity)); // Paper
        """);
        source.insert("after TheEndGatewayBlockEntity/teleportEntity(Level, BlockPos, BlockState, Entity, TheEndGatewayBlockEntity)/call teleport", """
                            entity1.teleportPassengers(); // Paper - teleport passengers as well, preventing invisible passengers post teleport.
        """);
        source.replace("before TheEndGatewayBlockEntity/teleportEntity(Level, BlockPos, BlockState, Entity, TheEndGatewayBlockEntity)/plus", "head TheEndGatewayBlockEntity/teleportEntity(Level, BlockPos, BlockState, Entity, TheEndGatewayBlockEntity)/block [12/12]", """
                        // Paper start - EntityTeleportEndGatewayEvent
                        org.bukkit.Location location = new org.bukkit.Location(world.getWorld(), blockposition1.getX() + 0.5D, blockposition1.getY(), blockposition1.getZ() + 0.5D);
                        location.setPitch(entity1.getXRot());
                        location.setYaw(entity1.getBukkitYaw());
                        org.bukkit.entity.Entity bukkitEntity = entity1.getBukkitEntity();
                        org.bukkit.event.entity.EntityTeleportEvent teleEvent = new com.destroystokyo.paper.event.entity.EntityTeleportEndGatewayEvent(bukkitEntity, bukkitEntity.getLocation(), location, new org.bukkit.craftbukkit.block.CraftEndGateway(world.getWorld(), blockEntity));
                        if (!teleEvent.callEvent() || teleEvent.getTo() == null) {
                            // Paper end - EntityTeleportEndGatewayEvent
        """);
    }
}
