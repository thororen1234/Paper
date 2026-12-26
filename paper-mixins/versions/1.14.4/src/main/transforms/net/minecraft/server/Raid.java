package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Raid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Raid/g", "after Raid/i", """
            public final Set<UUID> h = Sets.newHashSet(); // PAIL rename heroes, private -> public
            public long i; // PAIL rename activeTicks, private -> public
        """);
        source.replace("after Raid/m", "after Raid/o", """
            public float n; // PAIL rename originTotalHealth, private -> public
            public int o; // PAIL rename badOmenLevel, private -> public
        """);
        source.replace("after Raid/u", "after Raid/v", """
            public final int v; // PAIL rename totalWaves, private -> public
        """);
        source.insert("after Raid/f()", """

            // CraftBukkit start
            public boolean isInProgress() {
                return this.w == Status.ONGOING;
            }
            // CraftBukkit end
        """);
        source.insert("after Raid/o()/call getDifficulty", """
                            org.bukkit.craftbukkit.event.CraftEventFactory.callRaidStopEvent(this, org.bukkit.event.raid.RaidStopEvent.Reason.PEACE); // CraftBukkit
        """);
        source.insert("after Raid/o()/access LOSS", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callRaidFinishEvent(this, new java.util.ArrayList<>()); // CraftBukkit
        """);
        source.insert("after Raid/o()/block [9/40]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callRaidStopEvent(this, org.bukkit.event.raid.RaidStopEvent.Reason.NOT_IN_VILLAGE); // CraftBukkit
        """);
        source.insert("head Raid/o()/block [11/40]", """
                            org.bukkit.craftbukkit.event.CraftEventFactory.callRaidStopEvent(this, org.bukkit.event.raid.RaidStopEvent.Reason.TIMEOUT); // CraftBukkit
        """);
        source.insert("head Raid/o()/block [29/40]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callRaidStopEvent(this, org.bukkit.event.raid.RaidStopEvent.Reason.UNSPAWNABLE);  // CraftBukkit
        """);
        source.insert("before Raid/o()/call hasNext", """
                                List<org.bukkit.entity.Player> winners = new java.util.ArrayList<>(); // CraftBukkit
        """);
        source.insert("after Raid/o()/use CriterionTriggers", """
                                            winners.add(entityplayer.getBukkitEntity()); // CraftBukkit
        """);
        source.insert("tail Raid/o()/block [32/40]", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.callRaidFinishEvent(this, winners); // CraftBukkit
        """);
        source.insert("head Raid/o()/block [37/40]", """
                            org.bukkit.craftbukkit.event.CraftEventFactory.callRaidStopEvent(this, org.bukkit.event.raid.RaidStopEvent.Reason.FINISHED); // CraftBukkit
        """);
        source.insert("before Raid/b(BlockPosition)/k", """
                // CraftBukkit start
                EntityRaider leader = null;
                List<EntityRaider> raiders = new java.util.ArrayList<>();
                // CraftBukkit end
        """);
        source.insert("tail Raid/b(BlockPosition)/block [4/10]", """
                            leader = entityraider; // CraftBukkit
        """);
        source.insert("before Raid/b(BlockPosition)/access RAVAGER", """
                        raiders.add(entityraider); // CraftBukkit
        """);
        source.insert("after Raid/b(BlockPosition)/call startRiding", """
                                raiders.add(entityraider); // CraftBukkit
        """);
        source.insert("tail Raid/b(BlockPosition)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.callRaidSpawnWaveEvent(this, leader, raiders); // CraftBukkit
        """);
        source.replace("after Raid/a(int, EntityRaider, BlockPosition, boolean)/assignment", "after Raid/a(int, EntityRaider, BlockPosition, boolean)/call addEntity", """
                        this.k.addEntity(entityraider, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.RAID); // CraftBukkit
        """);
        source.insert("before Raid/Wave", """
            // CraftBukkit start - a method to get all raiders
            public java.util.Collection<EntityRaider> getRaiders() {
                return this.g.values().stream().flatMap(Set::stream).collect(java.util.stream.Collectors.toSet());
            }
            // CraftBukkit end

        """);
    }
}
