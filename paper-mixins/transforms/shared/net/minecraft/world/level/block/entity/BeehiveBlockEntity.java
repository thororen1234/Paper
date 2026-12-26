package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BeehiveBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BeehiveBlockEntity/annotation", """
            public int maxBees = MAX_OCCUPANTS; // CraftBukkit - allow setting max amount of bees a hive can hold
        """);
        source.replace("BeehiveBlockEntity/isFull()/call size", "        return this.stored.size() == this.maxBees; // CraftBukkit\n");
        source.insert("before BeehiveBlockEntity/emptyAllLivingFromHive(Player, BlockState, BeehiveBlockEntity.BeeReleaseStatus)/call releaseAllOccupants", """
                if (this.level == null) return; // Paper - do not fire from worldgen thread
        """);
        source.replace("BeehiveBlockEntity/emptyAllLivingFromHive(Player, BlockState, BeehiveBlockEntity.BeeReleaseStatus)/call setTarget", """
                                bee.setTarget(player, org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_PLAYER); // CraftBukkit
        """);
        if (source.version().equals("26.3")) {
            source.insert("before BeehiveBlockEntity/releaseAllOccupants(BlockState, BeehiveBlockEntity.BeeReleaseStatus)/call newArrayList", """
                    // CraftBukkit start - This allows us to bypass the night/rain/emergency check
                    return this.releaseBees(state, releaseStatus, false);
                }
                public List<Entity> releaseBees(final BlockState state, final BeehiveBlockEntity.BeeReleaseStatus releaseStatus, final boolean force) {
                    // CraftBukkit end - This allows us to bypass the night/rain/emergency check
            """);
        } else {
            source.insert("before BeehiveBlockEntity/releaseAllOccupants(BlockState, BeehiveBlockEntity.BeeReleaseStatus)/spawned", """
                    // CraftBukkit start - This allows us to bypass the night/rain/emergency check
                    return this.releaseBees(state, releaseStatus, false);
                }
                public List<Entity> releaseBees(final BlockState state, final BeehiveBlockEntity.BeeReleaseStatus releaseStatus, final boolean force) {
                    // CraftBukkit end - This allows us to bypass the night/rain/emergency check
            """);
        }
        source.replace("BeehiveBlockEntity/releaseAllOccupants(BlockState, BeehiveBlockEntity.BeeReleaseStatus)/call toOccupant", """
                        occupantEntry -> releaseOccupant(this.level, this.worldPosition, state, occupantEntry.toOccupant(), spawned, releaseStatus, this.savedFlowerPos, force) // CraftBukkit - This allows us to bypass the night/rain/emergency check
        """);
        source.insert("before BeehiveBlockEntity/getHoneyLevel(BlockState)", """
            // Paper start - Add EntityBlockStorage clearEntities
            public void clearBees() {
                this.stored.clear();
            }
            // Paper end - Add EntityBlockStorage clearEntities

        """);
        source.replace("BeehiveBlockEntity/addOccupant(Bee)/call size", """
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
        source.insert("before BeehiveBlockEntity/releaseOccupant(Level, BlockPos, BlockState, BeehiveBlockEntity.Occupant, List<Entity>, BeehiveBlockEntity.BeeReleaseStatus, BlockPos)", """
            // CraftBukkit start
            private static boolean releaseOccupant(final Level level, final BlockPos blockPos, final BlockState state, final BeehiveBlockEntity.Occupant beeData, final @Nullable List<Entity> spawned, final BeehiveBlockEntity.BeeReleaseStatus releaseStatus, final @Nullable BlockPos savedFlowerPos) {
                return releaseOccupant(level, blockPos, state, beeData, spawned, releaseStatus, savedFlowerPos, false);
            }
            // CraftBukkit end

        """);
        source.insert("after BeehiveBlockEntity/releaseOccupant(Level, BlockPos, BlockState, BeehiveBlockEntity.Occupant, List<Entity>, BeehiveBlockEntity.BeeReleaseStatus, BlockPos)/savedFlowerPos", """
                , final boolean force // CraftBukkit
        """);
        source.replace("BeehiveBlockEntity/releaseOccupant(Level, BlockPos, BlockState, BeehiveBlockEntity.Occupant, List<Entity>, BeehiveBlockEntity.BeeReleaseStatus, BlockPos)/call environmentAttributes", """
                if (!force && level.environmentAttributes().getValue(EnvironmentAttributes.BEES_STAY_IN_HIVE, blockPos) // CraftBukkit
        """);
        source.insert("before BeehiveBlockEntity/releaseOccupant(Level, BlockPos, BlockState, BeehiveBlockEntity.Occupant, List<Entity>, BeehiveBlockEntity.BeeReleaseStatus, BlockPos)/bee", """
                    // CraftBukkit start
                    if (entity instanceof Bee) {
                        float bbWidth = entity.getBbWidth();
                        double delta = frontBlocked ? 0.0 : 0.55 + bbWidth / 2.0F;
                        double spawnX = blockPos.getX() + 0.5 + delta * facing.getStepX();
                        double spawnY = blockPos.getY() + 0.5 - entity.getBbHeight() / 2.0F;
                        double spawnZ = blockPos.getZ() + 0.5 + delta * facing.getStepZ();
                        entity.snapTo(spawnX, spawnY, spawnZ, entity.getYRot(), entity.getXRot());
                    }
                    if (!level.addFreshEntity(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BEEHIVE)) return false; // CraftBukkit - SpawnReason, moved from below
                    // CraftBukkit end
        """);
        source.replace("BeehiveBlockEntity/releaseOccupant(Level, BlockPos, BlockState, BeehiveBlockEntity.Occupant, List<Entity>, BeehiveBlockEntity.BeeReleaseStatus, BlockPos)/call setValue", """
                                    // Paper start - Fire EntityChangeBlockEvent in more places
                                    BlockState newBlockState = state.setValue(BeehiveBlock.HONEY_LEVEL, honeyLevel + levelIncrease);

                                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, blockPos, newBlockState)) {
                                        level.setBlockAndUpdate(blockPos, newBlockState);
                                    }
                                    // Paper end - Fire EntityChangeBlockEvent in more places
        """);
        source.insert("before BeehiveBlockEntity/releaseOccupant(Level, BlockPos, BlockState, BeehiveBlockEntity.Occupant, List<Entity>, BeehiveBlockEntity.BeeReleaseStatus, BlockPos)/call getBbWidth", """
                        /* CraftBukkit start - move up
        """);
        source.insert("after BeehiveBlockEntity/releaseOccupant(Level, BlockPos, BlockState, BeehiveBlockEntity.Occupant, List<Entity>, BeehiveBlockEntity.BeeReleaseStatus, BlockPos)/call snapTo", """
                        */ // CraftBukkit end
        """);
        source.replace("BeehiveBlockEntity/releaseOccupant(Level, BlockPos, BlockState, BeehiveBlockEntity.Occupant, List<Entity>, BeehiveBlockEntity.BeeReleaseStatus, BlockPos)/call addFreshEntity", """
                    return true; // CraftBukkit - moved up
        """);
        source.insert("after BeehiveBlockEntity/tickOccupants(Level, BlockPos, BlockState, List<BeehiveBlockEntity.BeeData>, BlockPos)/if [2/3]", """
                        // Paper start - Fix bees aging inside; use exitTickCounter to keep actual bee life
                        else if (level.paperConfig().entities.behavior.cooldownFailedBeehiveReleases) {
                            data.exitTickCounter = data.occupant.minTicksInHive / 2;
                        }
                        // Paper end - Fix bees aging inside; use exitTickCounter to keep actual bee life
        """);
        if (source.version().equals("26.3")) {
            source.replace("BeehiveBlockEntity/loadAdditional(ValueInput)/call clear", """
                    this.stored = Lists.newArrayList(); // CraftBukkit - SPIGOT-7790: create new copy (may be modified in physics event triggered by honey change)
            """);
        } else {
            source.replace("BeehiveBlockEntity/loadAdditional(ValueInput)/call clear", """
                    this.stored = new ArrayList<>(); // CraftBukkit - SPIGOT-7790: create new copy (may be modified in physics event triggered by honey change)
            """);
        }
        source.insert("after BeehiveBlockEntity/loadAdditional(ValueInput)/access CODEC", """
                this.maxBees = input.getIntOr("Bukkit.MaxEntities", MAX_OCCUPANTS); // Paper - persist max bukkit occupants
        """);
        source.insert("after BeehiveBlockEntity/saveAdditional(ValueOutput)/call storeNullable", """
                output.putInt("Bukkit.MaxEntities", this.maxBees); // Paper - persist max bukkit occupants
        """);
        if (source.version().equals("26.3")) {
            source.replace("BeehiveBlockEntity/applyImplicitComponents(DataComponentGetter)/call clear", """
                    this.stored = Lists.newArrayList(); // CraftBukkit - SPIGOT-7790: create new copy (may be modified in physics event triggered by honey change)
            """);
        } else {
            source.replace("BeehiveBlockEntity/applyImplicitComponents(DataComponentGetter)/call clear", """
                    this.stored = new ArrayList<>(); // CraftBukkit - SPIGOT-7790: create new copy (may be modified in physics event triggered by honey change)
            """);
        }
        source.insert("before BeehiveBlockEntity/BeeData/ticksInHive", """
                private int exitTickCounter; // Paper - Fix bees aging inside hives; separate counter for checking if bee should exit to reduce exit attempts
        """);
        source.insert("after BeehiveBlockEntity/BeeData/<init>(BeehiveBlockEntity.Occupant)/call ticksInHive", """
                    this.exitTickCounter = this.ticksInHive; // Paper - Fix bees aging inside hives
        """);
        source.replace("BeehiveBlockEntity/BeeData/tick()/greater_than", """
                    this.ticksInHive++; // Paper - Fix bees aging inside hives
                    return this.exitTickCounter++ > this.occupant.minTicksInHive; // Paper - Fix bees aging inside hives
        """);
    }
}
