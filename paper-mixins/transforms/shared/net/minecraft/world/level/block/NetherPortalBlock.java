package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NetherPortalBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("NetherPortalBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call isSpawningMonsters", """
                    if (level.spigotConfig.enableZombiePigmenPortalSpawns && level.isSpawningMonsters() // Paper
            """);
        } else {
            source.replace("NetherPortalBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call isSpawningMonsters", """
                    if (level.paperConfig().entities.spawning.portalZombifiedPiglins.enabled && level.isSpawningMonsters() // Paper
            """);
        }
        source.replace("NetherPortalBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call spawn", """
                        Entity entity = EntityTypes.ZOMBIFIED_PIGLIN.spawn(level, pos.above(), EntitySpawnReason.STRUCTURE, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NETHER_PORTAL); // CraftBukkit - set spawn reason to NETHER_PORTAL
        """);
        if (source.version().equals("26.3")) {
            source.insert("before NetherPortalBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call getVehicle", """
                                // Paper start - Add option to nerf pigmen from nether portals
                                entity.fromNetherPortal = true;
                                if (level.paperConfig().entities.behavior.nerfPigmenFromNetherPortals) ((net.minecraft.world.entity.Mob) entity).aware = false;
                                // Paper end - Add option to nerf pigmen from nether portals
            """);
        } else {
            source.insert("before NetherPortalBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call getVehicle", """
                                // Paper start - Add option to nerf pigmen from nether portals
                                entity.fromNetherPortal = true;
                                if (level.paperConfig().entities.spawning.portalZombifiedPiglins.nerf) ((net.minecraft.world.entity.Mob) entity).aware = false;
                                // Paper end - Add option to nerf pigmen from nether portals
            """);
        }
        source.insert("before NetherPortalBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call canUsePortal", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.insert("before NetherPortalBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call setAsInsidePortal", """
                    // CraftBukkit start - Entity in portal
                    org.bukkit.event.entity.EntityPortalEnterEvent event = new org.bukkit.event.entity.EntityPortalEnterEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.util.CraftLocation.toBukkit(pos, level), org.bukkit.PortalType.NETHER); // Paper - add portal type
                    level.getCraftServer().getPluginManager().callEvent(event);
                    if (event.isCancelled()) return; // Paper - make cancellable
                    // CraftBukkit end
        """);
        source.replace("NetherPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/newDimension", """
                ResourceKey<Level> newDimension = currentLevel.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.NETHER ? Level.OVERWORLD : Level.NETHER; // CraftBukkit
        """);
        source.insert("before NetherPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/if", """
                // Paper start - Add EntityPortalReadyEvent
                io.papermc.paper.event.entity.EntityPortalReadyEvent portalReadyEvent = new io.papermc.paper.event.entity.EntityPortalReadyEvent(entity.getBukkitEntity(), newLevel == null ? null : newLevel.getWorld(), org.bukkit.PortalType.NETHER);
                if (!portalReadyEvent.callEvent()) {
                    entity.portalProcess = null;
                    return null;
                }
                newLevel = portalReadyEvent.getTargetWorld() == null ? null : ((org.bukkit.craftbukkit.CraftWorld) portalReadyEvent.getTargetWorld()).getHandle();
                // Paper end - Add EntityPortalReadyEvent
        """);
        source.replace("NetherPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/toNether", """
                boolean toNether = newLevel.getTypeKey() == net.minecraft.world.level.dimension.LevelStem.NETHER; // CraftBukkit
        """);
        source.replace("NetherPortalBlock/getPortalDestination(ServerLevel, Entity, BlockPos)/call getExitPortal", """
                // Paper start - Configurable portal search radius
                int portalSearchRadius = newLevel.paperConfig().environment.portalSearchRadius;
                if (entity.level().paperConfig().environment.portalSearchVanillaDimensionScaling && toNether) {
                    portalSearchRadius = (int) (portalSearchRadius / newLevel.dimensionType().coordinateScale());
                }
                // Paper end - Configurable portal search radius
                // CraftBukkit start
                org.bukkit.craftbukkit.event.PortalEventResult result = org.bukkit.craftbukkit.event.CraftEventFactory.handlePortalEvents(entity, org.bukkit.craftbukkit.util.CraftLocation.toBukkit(approximateExitPos, newLevel), org.bukkit.PortalType.NETHER, portalSearchRadius, newLevel.paperConfig().environment.portalCreateRadius); // Paper - use custom portal search radius
                if (result == null) {
                    return null;
                }
                newLevel = ((org.bukkit.craftbukkit.CraftWorld) result.to().getWorld()).getHandle();
                newWorldBorder = newLevel.getWorldBorder();
                approximateExitPos = newWorldBorder.clampToBounds(result.to().getX(), result.to().getY(), result.to().getZ());
                return this.getExitPortal(newLevel, entity, portalEntryPos, approximateExitPos, toNether, newWorldBorder, result);
                // CraftBukkit end
        """);
        source.insert("after NetherPortalBlock/getExitPortal(ServerLevel, Entity, BlockPos, BlockPos, boolean, WorldBorder)/worldBorder", """
                , org.bukkit.craftbukkit.event.PortalEventResult result // CraftBukkit
        """);
        source.replace("NetherPortalBlock/getExitPortal(ServerLevel, Entity, BlockPos, BlockPos, boolean, WorldBorder)/call findClosestPortalPosition", """
                Optional<BlockPos> exitPortalPos = newLevel.getPortalForcer().findClosestPortalPosition(approximateExitPos, worldBorder, result.searchRadius()); // CraftBukkit
        """);
        source.replace("after NetherPortalBlock/getExitPortal(ServerLevel, Entity, BlockPos, BlockPos, boolean, WorldBorder)/call placePortalTicket", "before NetherPortalBlock/getExitPortal(ServerLevel, Entity, BlockPos, BlockPos, boolean, WorldBorder)/call isSpectator", """
                } else if (result.canCreatePortal()) { // CraftBukkit
        """);
        source.replace("after NetherPortalBlock/getExitPortal(ServerLevel, Entity, BlockPos, BlockPos, boolean, WorldBorder)/if [2/3]", "before NetherPortalBlock/getExitPortal(ServerLevel, Entity, BlockPos, BlockPos, boolean, WorldBorder)/call level", "");
        source.replace("NetherPortalBlock/getExitPortal(ServerLevel, Entity, BlockPos, BlockPos, boolean, WorldBorder)/call createPortal", """
                    Optional<BlockUtil.FoundRectangle> createdExit = newLevel.getPortalForcer().createPortal(approximateExitPos, sourcePortalAxis, entity, result.createRadius()); // CraftBukkit
        """);
        source.replace("NetherPortalBlock/getExitPortal(ServerLevel, Entity, BlockPos, BlockPos, boolean, WorldBorder)/call error", """
                        // LOGGER.error("Unable to create a portal, likely target out of worldborder"); // CraftBukkit
        """);
        source.insert("after NetherPortalBlock/getExitPortal(ServerLevel, Entity, BlockPos, BlockPos, boolean, WorldBorder)/if [1/3]", """
                // CraftBukkit start
                else {
                    return null;
                }
                // CraftBukkit end
        """);
        source.replace("after NetherPortalBlock/createDimensionTransition(ServerLevel, BlockUtil.FoundRectangle, Direction.Axis, Vec3, Entity, TeleportTransition.PostTeleportTransition)/call union", "after NetherPortalBlock/createDimensionTransition(ServerLevel, BlockUtil.FoundRectangle, Direction.Axis, Vec3, Entity, TeleportTransition.PostTeleportTransition)/new TeleportTransition", """
                ).withCause(org.bukkit.event.player.PlayerTeleportEvent.TeleportCause.NETHER_PORTAL); // CraftBukkit
        """);
    }
}
