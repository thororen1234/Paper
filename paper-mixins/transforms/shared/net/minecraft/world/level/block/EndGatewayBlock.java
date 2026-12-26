package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EndGatewayBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EndGatewayBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call canUsePortal", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.insert("before EndGatewayBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call setAsInsidePortal", """
                    // Paper start - call EntityPortalEnterEvent
                    org.bukkit.event.entity.EntityPortalEnterEvent event = new org.bukkit.event.entity.EntityPortalEnterEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.util.CraftLocation.toBukkit(pos, level), org.bukkit.PortalType.END_GATEWAY); // Paper - add portal type
                    if (!event.callEvent()) return;
                    // Paper end - call EntityPortalEnterEvent
        """);
        source.replace("EndGatewayBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/call of", """
                            ? new TeleportTransition(currentLevel, teleportPosition, Vec3.ZERO, 0.0F, 0.0F, Set.of(), TeleportTransition.PLACE_PORTAL_TICKET).withCause(org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.END_GATEWAY) // CraftBukkit
        """);
        source.replace("after EndGatewayBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/use TeleportTransition [4/4]", "after EndGatewayBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/conditional_expression", """
                            ).withCause(org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.END_GATEWAY);  // CraftBukkit;
        """);
    }
}
