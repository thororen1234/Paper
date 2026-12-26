package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NetherPortalBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("NetherPortalBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call natural", """
                if (level.spigotConfig.enableZombiePigmenPortalSpawns && level.dimensionType().natural() // Spigot
        """);
        source.replace("NetherPortalBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/entity", """
                        Entity entity = EntityType.ZOMBIFIED_PIGLIN.spawn(level, pos.above(), EntitySpawnReason.STRUCTURE, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NETHER_PORTAL); // CraftBukkit - set spawn reason to NETHER_PORTAL
        """);
        source.insert("before NetherPortalBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/vehicle", """
                            // Paper start - Add option to nerf pigmen from nether portals
                            entity.fromNetherPortal = true;
                            if (level.paperConfig().entities.behavior.nerfPigmenFromNetherPortals) ((net.minecraft.world.entity.Mob) entity).aware = false;
                            // Paper end - Add option to nerf pigmen from nether portals
        """);
        source.insert("before NetherPortalBlock/entityInside(BlockState, Level, BlockPos, Entity)/if", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.insert("before NetherPortalBlock/entityInside(BlockState, Level, BlockPos, Entity)/use pos", """
                    // CraftBukkit start - Entity in portal
                    org.bukkit.event.entity.EntityPortalEnterEvent event = new org.bukkit.event.entity.EntityPortalEnterEvent(entity.getBukkitEntity(), new org.bukkit.Location(level.getWorld(), pos.getX(), pos.getY(), pos.getZ()), org.bukkit.PortalType.NETHER); // Paper - add portal type
                    level.getCraftServer().getPluginManager().callEvent(event);
                    if (event.isCancelled()) return; // Paper - make cancellable
                    // CraftBukkit end
        """);
        source.replace("NetherPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/resourceKey", """
                // CraftBukkit start
                ResourceKey<Level> resourceKey = level.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.NETHER ? Level.OVERWORLD : Level.NETHER;
        """);
        source.insert("before NetherPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/if", """
                // Paper start - Add EntityPortalReadyEvent
                io.papermc.paper.event.entity.EntityPortalReadyEvent portalReadyEvent = new io.papermc.paper.event.entity.EntityPortalReadyEvent(entity.getBukkitEntity(), level1 == null ? null : level1.getWorld(), org.bukkit.PortalType.NETHER);
                if (!portalReadyEvent.callEvent()) {
                    entity.portalProcess = null;
                    return null;
                }
                level1 = portalReadyEvent.getTargetWorld() == null ? null : ((org.bukkit.craftbukkit.CraftWorld) portalReadyEvent.getTargetWorld()).getHandle();
                // Paper end - Add EntityPortalReadyEvent
        """);
        source.replace("NetherPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/flag", """
                    boolean flag = level1.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.NETHER; // CraftBukkit
        """);
        source.replace("NetherPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/use pos", """
                    // Paper start - Configurable portal search radius
                    int portalSearchRadius = level1.paperConfig().environment.portalSearchRadius;
                    if (entity.level().paperConfig().environment.portalSearchVanillaDimensionScaling && flag) { // flag = is going to nether
                        portalSearchRadius = (int) (portalSearchRadius / level1.dimensionType().coordinateScale());
                    }
                    // Paper end - Configurable portal search radius
                    // CraftBukkit start
                    org.bukkit.craftbukkit.event.CraftPortalEvent event = entity.callPortalEvent(entity, org.bukkit.craftbukkit.util.CraftLocation.toBukkit(blockPos, level1.getWorld()), org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.NETHER_PORTAL, portalSearchRadius, level1.paperConfig().environment.portalCreateRadius); // Paper - use custom portal search radius
                    if (event == null) {
                        return null;
                    }
                    level1 = ((org.bukkit.craftbukkit.CraftWorld) event.getTo().getWorld()).getHandle();
                    worldBorder = level1.getWorldBorder();
                    blockPos = worldBorder.clampToBounds(event.getTo().getX(), event.getTo().getY(), event.getTo().getZ());
                    return this.getExitPortal(level1, entity, pos, blockPos, flag, worldBorder, event.getSearchRadius(), event.getCanCreatePortal(), event.getCreationRadius());
                    // CraftBukkit end
        """);
        source.replace("head NetherPortalBlock/getExitPortal(ServerLevel, Entity, BlockPos, BlockPos, boolean, WorldBorder)", "after NetherPortalBlock/getExitPortal(ServerLevel, Entity, BlockPos, BlockPos, boolean, WorldBorder)/optional", """
            private TeleportTransition getExitPortal(ServerLevel level, Entity entity, BlockPos pos, BlockPos exitPos, boolean isNether, WorldBorder worldBorder, int searchRadius, boolean canCreatePortal, int createRadius) { // CraftBukkit
                Optional<BlockPos> optional = level.getPortalForcer().findClosestPortalPosition(exitPos, worldBorder, searchRadius); // CraftBukkit
        """);
        source.replace("after NetherPortalBlock/getExitPortal(ServerLevel, Entity, BlockPos, BlockPos, boolean, WorldBorder)/entity1", "before NetherPortalBlock/getExitPortal(ServerLevel, Entity, BlockPos, BlockPos, boolean, WorldBorder)/axis", """
                } else if (canCreatePortal) { // CraftBukkit
        """);
        source.replace("NetherPortalBlock/getExitPortal(ServerLevel, Entity, BlockPos, BlockPos, boolean, WorldBorder)/use axis", """
                    Optional<BlockUtil.FoundRectangle> optional1 = level.getPortalForcer().createPortal(exitPos, axis, entity, createRadius); // CraftBukkit
        """);
        source.replace("NetherPortalBlock/getExitPortal(ServerLevel, Entity, BlockPos, BlockPos, boolean, WorldBorder)/call error", """
                        // LOGGER.error("Unable to create a portal, likely target out of worldborder"); // CraftBukkit
        """);
        source.insert("after NetherPortalBlock/getExitPortal(ServerLevel, Entity, BlockPos, BlockPos, boolean, WorldBorder)/if [1/2]", """
                // CraftBukkit start
                else {
                    return null;
                }
                // CraftBukkit end
        """);
        source.replace("before NetherPortalBlock/createDimensionTransition(ServerLevel, BlockUtil.FoundRectangle, Direction.Axis, Vec3, Entity, TeleportTransition.PostTeleportTransition)/use i", "tail NetherPortalBlock/createDimensionTransition(ServerLevel, BlockUtil.FoundRectangle, Direction.Axis, Vec3, Entity, TeleportTransition.PostTeleportTransition)", """
                return new TeleportTransition(level, vec31, Vec3.ZERO, i, 0.0F, Relative.union(Relative.DELTA, Relative.ROTATION), postTeleportTransition, org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.NETHER_PORTAL); // CraftBukkit
        """);
    }
}
