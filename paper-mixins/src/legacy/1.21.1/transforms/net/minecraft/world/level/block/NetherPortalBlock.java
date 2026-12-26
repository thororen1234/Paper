package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NetherPortalBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.3 {
        source.insert("before NetherPortalBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/entity1", """
                            // Paper start - Add option to nerf pigmen from nether portals
                            entity.fromNetherPortal = true;
                            if (world.paperConfig().entities.behavior.nerfPigmenFromNetherPortals) ((net.minecraft.world.entity.Mob) entity).aware = false;
                            // Paper end - Add option to nerf pigmen from nether portals
        """);
        source.insert("before NetherPortalBlock/entityInside(BlockState, Level, BlockPos, Entity)/if",
        //?} else {
        /*source.insert("after NetherPortalBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setPortalCooldown", """
                            entity.fromNetherPortal = true; // Paper - Add option to nerf pigmen from nether portals
                            if (world.paperConfig().entities.behavior.nerfPigmenFromNetherPortals) ((net.minecraft.world.entity.Mob) entity).aware = false; // Paper - Add option to nerf pigmen from nether portals
        """);
        source.insert("after NetherPortalBlock/entityInside(BlockState, Level, BlockPos, Entity)/pos",
        *///?}
            """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.replace("NetherPortalBlock/entityInside(BlockState, Level, BlockPos, Entity)/event", """
                    EntityPortalEnterEvent event = new EntityPortalEnterEvent(entity.getBukkitEntity(), new org.bukkit.Location(world.getWorld(), pos.getX(), pos.getY(), pos.getZ()), org.bukkit.PortalType.NETHER); // Paper - add portal type
        """);
        source.insert(
            //? if >= 1.21.3 {
            "after NetherPortalBlock/entityInside(BlockState, Level, BlockPos, Entity)/use event",
            //?} else {
            /*"after NetherPortalBlock/entityInside(BlockState, Level, BlockPos, Entity)/call callEvent",
            *///?}
            """
                    if (event.isCancelled()) return; // Paper - make cancellable
        """);
        source.insert("after NetherPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/worldserver1", """
                // Paper start - Add EntityPortalReadyEvent
                io.papermc.paper.event.entity.EntityPortalReadyEvent portalReadyEvent = new io.papermc.paper.event.entity.EntityPortalReadyEvent(entity.getBukkitEntity(), worldserver1 == null ? null : worldserver1.getWorld(), org.bukkit.PortalType.NETHER);
                if (!portalReadyEvent.callEvent()) {
                    entity.portalProcess = null;
                    return null;
                }
                worldserver1 = portalReadyEvent.getTargetWorld() == null ? null : ((org.bukkit.craftbukkit.CraftWorld) portalReadyEvent.getTargetWorld()).getHandle();
                // Paper end - Add EntityPortalReadyEvent
        """);
        source.replace(
            //? if >= 1.21.3 {
            "NetherPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/new TeleportTransition",
            //?} else {
            /*"NetherPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/new DimensionTransition",
            *///?}
            """
                    return null; // Paper - keep previous behavior of not firing PlayerTeleportEvent if the target world doesn't exist
        """);
        source.insert(
            //? if >= 1.21.3 {
            "after NetherPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/use d0",
            //?} else {
            /*"after NetherPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/multiply",
            *///?}
            """
                    // Paper start - Configurable portal search radius
                    int portalSearchRadius = worldserver1.paperConfig().environment.portalSearchRadius;
                    if (entity.level().paperConfig().environment.portalSearchVanillaDimensionScaling && flag) { // flag = is going to nether
                        portalSearchRadius = (int) (portalSearchRadius / worldserver1.dimensionType().coordinateScale());
                    }
                    // Paper end - Configurable portal search radius
        """);
        source.replace("NetherPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/event", """
                    CraftPortalEvent event = entity.callPortalEvent(entity, CraftLocation.toBukkit(blockposition1, worldserver1.getWorld()), PlayerTeleportEvent.TeleportCause.NETHER_PORTAL, portalSearchRadius, worldserver1.paperConfig().environment.portalCreateRadius); // Paper - use custom portal search radius
        """);
    }
}
