package io.papermc.paper.transforms.net.minecraft.world.entity.raid;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Raid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Raid/call getPlacementType", """
            // Paper start
            private static final String PDC_NBT_KEY = "BukkitValues";
            private static final org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry PDC_TYPE_REGISTRY = new org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry();
            public final org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer persistentDataContainer;
            public int idOrNegativeOne = -1;
            // Paper end
        """);
        source.insert("after Raid/use UUIDUtil", """
                        , org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer.createCodec(PDC_TYPE_REGISTRY).lenientOptionalFieldOf(PDC_NBT_KEY) // Paper - add persistent data container
                            .forGetter(raid -> raid.persistentDataContainer.isEmpty() ? java.util.Optional.empty() : java.util.Optional.of(raid.persistentDataContainer)) // Paper - add persistent data container
        """);
        source.insert("after Raid/<init>(BlockPos, Difficulty)/use Raid", """
                this.persistentDataContainer = new org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer(PDC_TYPE_REGISTRY); // Paper - add persistent data container
        """);
        source.insert("before Raid/<init>(boolean, boolean, long, int, int, int, int, float, int, Raid.RaidStatus, BlockPos, Set<UUID>)/block", """
                , final Optional<org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer> persistentDataContainer // Paper - add persistent data container
        """);
        source.insert("after Raid/<init>(boolean, boolean, long, int, int, int, int, float, int, Raid.RaidStatus, BlockPos, Set<UUID>)/call addAll", """
                this.persistentDataContainer = persistentDataContainer.orElseGet(() -> new org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer(PDC_TYPE_REGISTRY)); // Paper - add persistent data container
        """);
        source.insert("before Raid/getTotalHealth()", """
            // CraftBukkit start
            public boolean isInProgress() {
                return this.status == RaidStatus.ONGOING;
            }
            // CraftBukkit end

        """);
        source.insert("after Raid/tick(ServerLevel)/call getDifficulty", """
                            org.bukkit.craftbukkit.event.CraftEventFactory.callRaidStopEvent(level, this, org.bukkit.event.raid.RaidStopEvent.Reason.PEACE); // CraftBukkit
        """);
        source.insert("after Raid/tick(ServerLevel)/access LOSS", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callRaidFinishEvent(level, this, new java.util.ArrayList<>()); // CraftBukkit
        """);
        source.insert("before Raid/tick(ServerLevel)/call stop [2/5]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callRaidStopEvent(level, this, org.bukkit.event.raid.RaidStopEvent.Reason.NOT_IN_VILLAGE); // CraftBukkit
        """);
        source.insert("before Raid/tick(ServerLevel)/call stop [3/5]", """
                            org.bukkit.craftbukkit.event.CraftEventFactory.callRaidStopEvent(level, this, org.bukkit.event.raid.RaidStopEvent.Reason.TIMEOUT); // CraftBukkit
        """);
        source.insert("before Raid/tick(ServerLevel)/call stop [4/5]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callRaidStopEvent(level, this, org.bukkit.event.raid.RaidStopEvent.Reason.UNSPAWNABLE); // CraftBukkit
        """);
        source.insert("before Raid/tick(ServerLevel)/heroUUID", """
                                List<org.bukkit.entity.Player> winners = new java.util.ArrayList<>(); // CraftBukkit
        """);
        source.insert("after Raid/tick(ServerLevel)/call trigger", "                                    winners.add(playerHero.getBukkitEntity()); // CraftBukkit\n");
        source.insert("after Raid/tick(ServerLevel)/enhanced_for_loop", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callRaidFinishEvent(level, this, winners); // CraftBukkit
        """);
        source.insert("before Raid/tick(ServerLevel)/call stop [5/5]", """
                            org.bukkit.craftbukkit.event.CraftEventFactory.callRaidStopEvent(level, this, org.bukkit.event.raid.RaidStopEvent.Reason.FINISHED); // CraftBukkit
        """);
        source.insert("after Raid/spawnGroup(ServerLevel, BlockPos)/call setDirty", """
                org.bukkit.craftbukkit.event.CraftEventFactory.callRaidSpawnWaveEvent(level, this, java.util.Objects.requireNonNull(this.getLeader(groupNumber)), this.groupRaiderMap.get(groupNumber)); // CraftBukkit
        """);
        source.replace("Raid/joinRaid(ServerLevel, int, Raider, BlockPos, boolean)/call addFreshEntityWithPassengers", """
                        level.addFreshEntityWithPassengers(raider, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.RAID); // CraftBukkit
        """);
        source.insert("before Raid/RaidStatus", """
            // CraftBukkit start - a method to get all raiders
            public java.util.Collection<Raider> getRaiders() {
                return this.groupRaiderMap.values().stream().flatMap(Set::stream).collect(java.util.stream.Collectors.toSet());
            }
            // CraftBukkit end

        """);
    }
}
