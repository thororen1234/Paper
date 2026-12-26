package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityBeehive implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after TileEntityBeehive/flowerPos", """
            public int maxBees = 3; // CraftBukkit - allow setting max amount of bees a hive can hold
        """);
        source.replace("head TileEntityBeehive/isFull()", "tail TileEntityBeehive/isFull()", """
                return this.bees.size() == this.maxBees; // CraftBukkit
        """);
        source.replace("after TileEntityBeehive/a(EntityHuman, IBlockData, TileEntityBeehive.ReleaseStatus)/call isSedated", "after TileEntityBeehive/a(EntityHuman, IBlockData, TileEntityBeehive.ReleaseStatus)/call setGoalTarget", """
                                    entitybee.setGoalTarget(entityhuman, org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_PLAYER, true); // CraftBukkit
        """);
        source.insert("head TileEntityBeehive/releaseBees(IBlockData, TileEntityBeehive.ReleaseStatus)", """
                // CraftBukkit start - This allows us to bypass the night/rain/emergency check
                return releaseBees(iblockdata, tileentitybeehive_releasestatus, false);
            }

            public List<Entity> releaseBees(IBlockData iblockdata, TileEntityBeehive.ReleaseStatus tileentitybeehive_releasestatus, boolean force) {
        """);
        source.replace("TileEntityBeehive/releaseBees(IBlockData, TileEntityBeehive.ReleaseStatus)/call releaseBee", """
                    return this.releaseBee(iblockdata, tileentitybeehive_hivebee, list, tileentitybeehive_releasestatus, force);
                    // CraftBukkit end
        """);
        source.insert("before TileEntityBeehive/a(IBlockData)", """
            // Paper start - Add EntityBlockStorage clearEntities
            public void clearBees() {
                this.bees.clear();
            }
            // Paper end
        """);
        source.replace("head TileEntityBeehive/a(Entity, boolean, int)", "after TileEntityBeehive/a(Entity, boolean, int)/less_than", """
                if (this.bees.size() < this.maxBees) { // CraftBukkit
                    // CraftBukkit start
                    if (this.world != null) {
                        org.bukkit.event.entity.EntityEnterBlockEvent event = new org.bukkit.event.entity.EntityEnterBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, getPosition()));
                        org.bukkit.Bukkit.getPluginManager().callEvent(event);
                        if (event.isCancelled()) {
                            if (entity instanceof EntityBee) {
                                ((EntityBee) entity).setCannotEnterHiveTicks(400);
                            }
                            return;
                        }
                    }
                    // CraftBukkit end
        """);
        source.replace("head TileEntityBeehive/releaseBee(IBlockData, TileEntityBeehive.HiveBee, List<Entity>, TileEntityBeehive.ReleaseStatus)", "after TileEntityBeehive/releaseBee(IBlockData, TileEntityBeehive.HiveBee, List<Entity>, TileEntityBeehive.ReleaseStatus)/call isNight", """
                // CraftBukkit start - This allows us to bypass the night/rain/emergency check
                return releaseBee(iblockdata, tileentitybeehive_hivebee, list, tileentitybeehive_releasestatus, false);
            }

            private boolean releaseBee(IBlockData iblockdata, TileEntityBeehive.HiveBee tileentitybeehive_hivebee, @Nullable List<Entity> list, TileEntityBeehive.ReleaseStatus tileentitybeehive_releasestatus, boolean force) {
                if (!force && (this.world.isNight() || this.world.isRaining()) && tileentitybeehive_releasestatus != TileEntityBeehive.ReleaseStatus.EMERGENCY) {
                    // CraftBukkit end
        """);
        source.insert("before TileEntityBeehive/releaseBee(IBlockData, TileEntityBeehive.HiveBee, List<Entity>, TileEntityBeehive.ReleaseStatus)/instance_of", """
                                // CraftBukkit start
                                if (entity instanceof EntityBee) {
                                    float f = entity.getWidth();
                                    double d0 = flag ? 0.0D : 0.55D + (double) (f / 2.0F);
                                    double d1 = (double) blockposition.getX() + 0.5D + d0 * (double) enumdirection.getAdjacentX();
                                    double d2 = (double) blockposition.getY() + 0.5D - (double) (entity.getHeight() / 2.0F);
                                    double d3 = (double) blockposition.getZ() + 0.5D + d0 * (double) enumdirection.getAdjacentZ();

                                    entity.setPositionRotation(d1, d2, d3, entity.yaw, entity.pitch);
                                }
                                if (!this.world.addEntity(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BEEHIVE)) return false; // CraftBukkit - SpawnReason, moved from below
                                // CraftBukkit end
        """);
        source.insert("before TileEntityBeehive/releaseBee(IBlockData, TileEntityBeehive.HiveBee, List<Entity>, TileEntityBeehive.ReleaseStatus)/f", """
                                    /* // CraftBukkit start
        """);
        source.insert("after TileEntityBeehive/releaseBee(IBlockData, TileEntityBeehive.HiveBee, List<Entity>, TileEntityBeehive.ReleaseStatus)/call setPositionRotation", """
                                     */ // CraftBukkit end
        """);
        source.replace("after TileEntityBeehive/releaseBee(IBlockData, TileEntityBeehive.HiveBee, List<Entity>, TileEntityBeehive.ReleaseStatus)/call playSound", "after TileEntityBeehive/releaseBee(IBlockData, TileEntityBeehive.HiveBee, List<Entity>, TileEntityBeehive.ReleaseStatus)/call addEntity", """
                                return true; // return this.world.addEntity(entity); // CraftBukkit - moved up
        """);
        source.insert("after TileEntityBeehive/y()/call remove", """
                            // CraftBukkit start
                        } else {
                            tileentitybeehive_hivebee.ticksInHive = tileentitybeehive_hivebee.minOccupationTicks / 2; // Not strictly Vanilla behaviour in cases where bees cannot spawn but still reasonable
                            // CraftBukkit end
        """);
        source.insert("tail TileEntityBeehive/load(IBlockData, NBTTagCompound)", """
                // CraftBukkit start
                if (nbttagcompound.hasKey("Bukkit.MaxEntities")) {
                    this.maxBees = nbttagcompound.getInt("Bukkit.MaxEntities");
                }
                // CraftBukkit end
        """);
        source.insert("after TileEntityBeehive/save(NBTTagCompound)/if", """
                nbttagcompound.setInt("Bukkit.MaxEntities", this.maxBees); // CraftBukkit
        """);
    }
}
