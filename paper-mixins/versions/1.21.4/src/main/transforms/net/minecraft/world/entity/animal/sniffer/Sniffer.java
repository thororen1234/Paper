package io.papermc.paper.transforms.net.minecraft.world.entity.animal.sniffer;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Sniffer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Sniffer/dropSeed()/use serverLevel1", """
                        // CraftBukkit start - handle EntityDropItemEvent
                        org.bukkit.event.entity.EntityDropItemEvent event = new org.bukkit.event.entity.EntityDropItemEvent(this.getBukkitEntity(), (org.bukkit.entity.Item) itemEntity.getBukkitEntity());
                        org.bukkit.Bukkit.getPluginManager().callEvent(event);
                        if (event.isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.insert("head Sniffer/spawnChildFromBreeding(ServerLevel, Animal)/block", """
                // Paper start - Add EntityFertilizeEggEvent event
                final io.papermc.paper.event.entity.EntityFertilizeEggEvent result = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityFertilizeEggEvent(this, mate);
                if (result.isCancelled()) return;
                // Paper end - Add EntityFertilizeEggEvent event
        """);
        source.replace("Sniffer/spawnChildFromBreeding(ServerLevel, Animal)/use mate", """
                this.finalizeSpawnChildFromBreeding(level, mate, null, result.getExperience()); // Paper - Add EntityFertilizeEggEvent event
                if (this.spawnAtLocation(level, itemEntity) != null) { // Paper - Call EntityDropItemEvent
        """);
        source.replace("before Sniffer/spawnChildFromBreeding(ServerLevel, Animal)/call addFreshEntity", "tail Sniffer/spawnChildFromBreeding(ServerLevel, Animal)", """
                } // Paper - Call EntityDropItemEvent
        """);
    }
}
