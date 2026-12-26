package io.papermc.paper.transforms.net.minecraft.server;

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
        source.replace("before TileEntityBeehive/a(IBlockData, TileEntityBeehive.ReleaseStatus)", "head TileEntityBeehive/a(IBlockData, TileEntityBeehive.ReleaseStatus)", """
            // CraftBukkit start - This allows us to bypass the night/rain/emergency check
            private List<Entity> a(IBlockData iblockdata, TileEntityBeehive.ReleaseStatus tileentitybeehive_releasestatus) { // PAIL rename releaseBees
                return releaseBees(iblockdata, tileentitybeehive_releasestatus, false);
            }

            public List<Entity> releaseBees(IBlockData iblockdata, TileEntityBeehive.ReleaseStatus tileentitybeehive_releasestatus, boolean force) {
        """);
        source.replace("TileEntityBeehive/a(IBlockData, TileEntityBeehive.ReleaseStatus)/call a", """
                    return this.releaseBee(iblockdata, tileentitybeehive_hivebee.entityData, list, tileentitybeehive_releasestatus, force);
                    // CraftBukkit end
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
        source.replace("before TileEntityBeehive/a(IBlockData, NBTTagCompound, List<Entity>, TileEntityBeehive.ReleaseStatus)", "head TileEntityBeehive/a(IBlockData, NBTTagCompound, List<Entity>, TileEntityBeehive.ReleaseStatus)", """
            // CraftBukkit start - This allows us to bypass the night/rain/emergency check
            private boolean a(IBlockData iblockdata, NBTTagCompound nbttagcompound, @Nullable List<Entity> list, TileEntityBeehive.ReleaseStatus tileentitybeehive_releasestatus) { // PAIL rename releaseBee
                return releaseBee(iblockdata, nbttagcompound, list, tileentitybeehive_releasestatus, false);
            }

            private boolean releaseBee(IBlockData iblockdata, NBTTagCompound nbttagcompound, @Nullable List<Entity> list, TileEntityBeehive.ReleaseStatus tileentitybeehive_releasestatus, boolean force) {
        """);
        source.replace("TileEntityBeehive/a(IBlockData, NBTTagCompound, List<Entity>, TileEntityBeehive.ReleaseStatus)/call isNight", """
                if (!force && (this.world.isNight() || this.world.isRaining()) && tileentitybeehive_releasestatus != TileEntityBeehive.ReleaseStatus.EMERGENCY) {
                    // CraftBukkit end
        """);
        source.insert("before TileEntityBeehive/a(IBlockData, NBTTagCompound, List<Entity>, TileEntityBeehive.ReleaseStatus)/instance_of", """
                                if (!this.world.addEntity(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BEEHIVE)) return false; // CraftBukkit - SpawnReason, moved from below
        """);
        source.replace("after TileEntityBeehive/a(IBlockData, NBTTagCompound, List<Entity>, TileEntityBeehive.ReleaseStatus)/call playSound", "after TileEntityBeehive/a(IBlockData, NBTTagCompound, List<Entity>, TileEntityBeehive.ReleaseStatus)/call addEntity", """
                                return true; // return this.world.addEntity(entity); // CraftBukkit - moved up
        """);
        source.insert("after TileEntityBeehive/y()/if [2/2]", """
                        // CraftBukkit start
                        else {
                            tileentitybeehive_hivebee.ticksInHive = tileentitybeehive_hivebee.minOccupationTicks / 2; // Not strictly Vanilla behaviour in cases where bees cannot spawn but still reasonable
                        }
                        // CraftBukkit end
        """);
        source.insert("tail TileEntityBeehive/load(NBTTagCompound)", """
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
