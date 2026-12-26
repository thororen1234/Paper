package io.papermc.paper.transforms.net.minecraft.world.entity.raid;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Raid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Raid/call empty", """
            // Paper start
            private static final String PDC_NBT_KEY = "BukkitValues";
            private static final org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry PDC_TYPE_REGISTRY = new org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry();
            public final org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer persistentDataContainer = new org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer(PDC_TYPE_REGISTRY);
            // Paper end
        """);
        source.insert("tail Raid/<init>(ServerLevel, CompoundTag)", """
                // Paper start
                if (compound.contains(PDC_NBT_KEY, net.minecraft.nbt.Tag.TAG_COMPOUND)) {
                    this.persistentDataContainer.putAll(compound.getCompound(PDC_NBT_KEY));
                }
                // Paper end
        """);
        source.insert("before Raid/getTotalHealth()", """
            // CraftBukkit start
            public boolean isInProgress() {
                return this.status == RaidStatus.ONGOING;
            }
            // CraftBukkit end

        """);
        source.insert("after Raid/tick()/use Difficulty", """
                            org.bukkit.craftbukkit.event.CraftEventFactory.callRaidStopEvent(this, org.bukkit.event.raid.RaidStopEvent.Reason.PEACE); // CraftBukkit
        """);
        source.insert("after Raid/tick()/access LOSS", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callRaidFinishEvent(this, new java.util.ArrayList<>()); // CraftBukkit
        """);
        source.insert("head Raid/tick()/block [10/40]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callRaidStopEvent(this, org.bukkit.event.raid.RaidStopEvent.Reason.NOT_IN_VILLAGE); // CraftBukkit
        """);
        source.insert("head Raid/tick()/block [11/40]", """
                            org.bukkit.craftbukkit.event.CraftEventFactory.callRaidStopEvent(this, org.bukkit.event.raid.RaidStopEvent.Reason.TIMEOUT); // CraftBukkit
        """);
        source.insert("head Raid/tick()/block [28/40]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callRaidStopEvent(this, org.bukkit.event.raid.RaidStopEvent.Reason.UNSPAWNABLE); // CraftBukkit
        """);
        source.insert("before Raid/tick()/uuid", """
                                List<org.bukkit.entity.Player> winners = new java.util.ArrayList<>(); // CraftBukkit
        """);
        source.insert("after Raid/tick()/call trigger", """
                                                winners.add(serverPlayer.getBukkitEntity()); // CraftBukkit
        """);
        source.insert("after Raid/tick()/enhanced_for_loop", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callRaidFinishEvent(this, winners); // CraftBukkit
        """);
        source.insert("head Raid/tick()/block [37/40]", """
                            org.bukkit.craftbukkit.event.CraftEventFactory.callRaidStopEvent(this, org.bukkit.event.raid.RaidStopEvent.Reason.FINISHED); // CraftBukkit
        """);
        source.insert("before Raid/spawnGroup(BlockPos)/use Raid", """
                // CraftBukkit start
                Raider leader = null;
                List<Raider> raiders = new java.util.ArrayList<>();
                // CraftBukkit end
        """);
        source.insert("tail Raid/spawnGroup(BlockPos)/block [5/11]", """
                            leader = raider; // CraftBukkit
        """);
        source.insert("before Raid/spawnGroup(BlockPos)/access RAVAGER", """
                        raiders.add(raider); // CraftBukkit
        """);
        source.insert("after Raid/spawnGroup(BlockPos)/call startRiding", """
                                raiders.add(raider); // CraftBukkit
        """);
        source.insert("tail Raid/spawnGroup(BlockPos)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.callRaidSpawnWaveEvent(this, leader, raiders); // CraftBukkit
        """);
        source.replace("Raid/joinRaid(int, Raider, BlockPos, boolean)/call addFreshEntityWithPassengers", """
                        this.level.addFreshEntityWithPassengers(raider, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.RAID); // CraftBukkit
        """);
        source.insert("before Raid/save(CompoundTag)/return", """
                // Paper start
                if (!this.persistentDataContainer.isEmpty()) {
                    compound.put(PDC_NBT_KEY, this.persistentDataContainer.toTagCompound());
                }
                // Paper end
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
