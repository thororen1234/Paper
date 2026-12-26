package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EndGatewayBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EndGatewayBlock/entityInside(BlockState, Level, BlockPos, Entity)/if", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.insert("before EndGatewayBlock/entityInside(BlockState, Level, BlockPos, Entity)/use this", """
                    // Paper start - call EntityPortalEnterEvent
                    org.bukkit.event.entity.EntityPortalEnterEvent event = new org.bukkit.event.entity.EntityPortalEnterEvent(entity.getBukkitEntity(), new org.bukkit.Location(level.getWorld(), pos.getX(), pos.getY(), pos.getZ()), org.bukkit.PortalType.END_GATEWAY); // Paper - add portal type
                    if (!event.callEvent()) return;
                    // Paper end - call EntityPortalEnterEvent
        """);
        source.replace("EndGatewayBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/call of", """
                            ? new TeleportTransition(level, portalPosition, Vec3.ZERO, 0.0F, 0.0F, Set.of(), TeleportTransition.PLACE_PORTAL_TICKET, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.END_GATEWAY) // CraftBukkit
        """);
        source.replace("EndGatewayBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/call union", """
                                level, portalPosition, Vec3.ZERO, 0.0F, 0.0F, Relative.union(Relative.DELTA, Relative.ROTATION), TeleportTransition.PLACE_PORTAL_TICKET, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.END_GATEWAY // CraftBukkit
        """);
    }
}
