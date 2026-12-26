package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BeehiveBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BeehiveBlockEntity/use BlockPos", """
            public int maxBees = MAX_OCCUPANTS; // CraftBukkit - allow setting max amount of bees a hive can hold
        """);
        source.replace("head BeehiveBlockEntity/isFull()", "tail BeehiveBlockEntity/isFull()", """
                return this.stored.size() == this.maxBees; // CraftBukkit
        """);
        source.replace("BeehiveBlockEntity/emptyAllLivingFromHive(Player, BlockState, BeehiveBlockEntity.BeeReleaseStatus)/call setTarget", """
                                    bee.setTarget(player, org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_PLAYER, true); // CraftBukkit
        """);
        source.insert("head BeehiveBlockEntity/releaseAllOccupants(BlockState, BeehiveBlockEntity.BeeReleaseStatus)", """
                // CraftBukkit start - This allows us to bypass the night/rain/emergency check
                return this.releaseBees(state, releaseStatus, false);
            }

            public List<Entity> releaseBees(BlockState state, BeehiveBlockEntity.BeeReleaseStatus releaseStatus, boolean force) {
                // CraftBukkit end - This allows us to bypass t he night/rain/emergecny check
        """);
        source.replace("BeehiveBlockEntity/releaseAllOccupants(BlockState, BeehiveBlockEntity.BeeReleaseStatus)/data", """
                this.stored.removeIf(data -> releaseOccupant(this.level, this.worldPosition, state, data.toOccupant(), list, releaseStatus, this.savedFlowerPos, force)); // CraftBukkit - This allows us to bypass t he night/rain/emergecny check
        """);
        source.insert("before BeehiveBlockEntity/getHoneyLevel(BlockState)", """
            // Paper start - Add EntityBlockStorage clearEntities
            public void clearBees() {
                this.stored.clear();
            }
            // Paper end - Add EntityBlockStorage clearEntities
        """);
        source.replace("head BeehiveBlockEntity/addOccupant(Bee)", "after BeehiveBlockEntity/addOccupant(Bee)/call size", """
                if (this.stored.size() < this.maxBees) { // CraftBukkit
                    // CraftBukkit start
                    if (this.level != null) {
                        org.bukkit.event.entity.EntityEnterBlockEvent event = new org.bukkit.event.entity.EntityEnterBlockEvent(bee.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(this.level, this.getBlockPos()));
                        if (!event.callEvent()) {
                            bee.setStayOutOfHiveCountdown(MIN_TICKS_BEFORE_REENTERING_HIVE);
                            return;
                        }
                    }
                    // CraftBukkit end
        """);
        source.replace("BeehiveBlockEntity/addOccupant(Bee)/call discard", """
                    bee.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.ENTER_BLOCK); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("BeehiveBlockEntity/releaseOccupant(Level, BlockPos, BlockState, BeehiveBlockEntity.Occupant, List<Entity>, BeehiveBlockEntity.BeeReleaseStatus, BlockPos)/call isNightOrRaining", """
                // CraftBukkit start
                return releaseOccupant(level, pos, state, occupant, storedInHives, releaseStatus, storedFlowerPos, false);
            }
            private static boolean releaseOccupant(
                Level level,
                BlockPos pos,
                BlockState state,
                BeehiveBlockEntity.Occupant occupant,
                @Nullable List<Entity> storedInHives,
                BeehiveBlockEntity.BeeReleaseStatus releaseStatus,
                @Nullable BlockPos storedFlowerPos,
                boolean force
            ) {
                if (!force && Bee.isNightOrRaining(level) && releaseStatus != BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY) {
                // CraftBukkit end
        """);
        source.insert("before BeehiveBlockEntity/releaseOccupant(Level, BlockPos, BlockState, BeehiveBlockEntity.Occupant, List<Entity>, BeehiveBlockEntity.BeeReleaseStatus, BlockPos)/bee", """
                            // CraftBukkit start
                            if (entity instanceof Bee) {
                                float bbWidth = entity.getBbWidth();
                                double d = flag ? 0.0 : 0.55 + bbWidth / 2.0F;
                                double d1 = pos.getX() + 0.5 + d * direction.getStepX();
                                double d2 = pos.getY() + 0.5 - entity.getBbHeight() / 2.0F;
                                double d3 = pos.getZ() + 0.5 + d * direction.getStepZ();
                                entity.moveTo(d1, d2, d3, entity.getYRot(), entity.getXRot());
                            }
                            if (!level.addFreshEntity(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BEEHIVE)) return false; // CraftBukkit - SpawnReason, moved from below
                            // CraftBukkit end
        """);
        source.replace("BeehiveBlockEntity/releaseOccupant(Level, BlockPos, BlockState, BeehiveBlockEntity.Occupant, List<Entity>, BeehiveBlockEntity.BeeReleaseStatus, BlockPos)/use Integer", """
                                            // Paper start - Fire EntityChangeBlockEvent in more places
                                            BlockState newBlockState = state.setValue(BeehiveBlock.HONEY_LEVEL, Integer.valueOf(honeyLevel + i));

                                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, pos, newBlockState)) {
                                                level.setBlockAndUpdate(pos, newBlockState);
                                            }
                                            // Paper end - Fire EntityChangeBlockEvent in more places
        """);
        source.insert("before BeehiveBlockEntity/releaseOccupant(Level, BlockPos, BlockState, BeehiveBlockEntity.Occupant, List<Entity>, BeehiveBlockEntity.BeeReleaseStatus, BlockPos)/bbWidth", """
                                /* CraftBukkit start - move up
        """);
        source.insert("after BeehiveBlockEntity/releaseOccupant(Level, BlockPos, BlockState, BeehiveBlockEntity.Occupant, List<Entity>, BeehiveBlockEntity.BeeReleaseStatus, BlockPos)/use d1", """
                                */ // CraftBukkit end
        """);
        source.replace("BeehiveBlockEntity/releaseOccupant(Level, BlockPos, BlockState, BeehiveBlockEntity.Occupant, List<Entity>, BeehiveBlockEntity.BeeReleaseStatus, BlockPos)/call addFreshEntity", """
                            return true; // CraftBukkit - moved up
        """);
        source.insert("tail BeehiveBlockEntity/tickOccupants(Level, BlockPos, BlockState, List<BeehiveBlockEntity.BeeData>, BlockPos)/block [3/5]", """
                        // Paper start - Fix bees aging inside; use exitTickCounter to keep actual bee life
                        else {
                            beeData.exitTickCounter = beeData.occupant.minTicksInHive / 2;
                        }
                        // Paper end - Fix bees aging inside; use exitTickCounter to keep actual bee life
        """);
        source.replace("BeehiveBlockEntity/loadAdditional(CompoundTag, HolderLookup.Provider)/call clear", """
                this.stored = Lists.newArrayList(); // CraftBukkit - SPIGOT-7790: create new copy (may be modified in physics event triggered by honey change)
        """);
        source.insert("tail BeehiveBlockEntity/loadAdditional(CompoundTag, HolderLookup.Provider)", """
                // CraftBukkit start
                if (tag.contains("Bukkit.MaxEntities")) {
                    this.maxBees = tag.getInt("Bukkit.MaxEntities");
                }
                // CraftBukkit end
        """);
        source.insert("tail BeehiveBlockEntity/saveAdditional(CompoundTag, HolderLookup.Provider)", """
                tag.putInt("Bukkit.MaxEntities", this.maxBees); // CraftBukkit
        """);
        source.replace("BeehiveBlockEntity/applyImplicitComponents(BlockEntity.DataComponentInput)/call clear", """
                this.stored = Lists.newArrayList(); // CraftBukkit - SPIGOT-7790: create new copy (may be modified in physics event triggered by honey change)
        """);
        source.insert("before BeehiveBlockEntity/BeeData/ticksInHive", """
                private int exitTickCounter; // Paper - Fix bees aging inside hives; separate counter for checking if bee should exit to reduce exit attempts
        """);
        source.insert("tail BeehiveBlockEntity/BeeData/<init>(BeehiveBlockEntity.Occupant)", """
                    this.exitTickCounter = this.ticksInHive; // Paper - Fix bees aging inside hives
        """);
        source.replace("head BeehiveBlockEntity/BeeData/tick()", "tail BeehiveBlockEntity/BeeData/tick()", """
                    this.ticksInHive++; // Paper - Fix bees aging inside hives
                    return this.exitTickCounter++ > this.occupant.minTicksInHive; // Paper - Fix bees aging inside hives
        """);
        source.insert("head BeehiveBlockEntity/Occupant/setBeeReleaseData(int, Bee)", """
                    if (!bee.ageLocked) { // Paper - Honor ageLock
        """);
        source.insert("tail BeehiveBlockEntity/Occupant/setBeeReleaseData(int, Bee)", """
                    } // Paper - Honor ageLock
        """);
    }
}
