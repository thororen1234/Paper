package io.papermc.paper.transforms.net.minecraft.world.entity.animal.sniffer;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Sniffer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head Sniffer/spawnChildFromBreeding(ServerLevel, Animal)/block", """
                // Paper start - Add EntityFertilizeEggEvent event
                final io.papermc.paper.event.entity.EntityFertilizeEggEvent result = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityFertilizeEggEvent(this, other);
                if (result.isCancelled()) return;
                // Paper end - Add EntityFertilizeEggEvent event

        """);
        //? if >= 1.21.3 {
        source.replace("Sniffer/spawnChildFromBreeding(ServerLevel, Animal)/type_cast", """
                this.finalizeSpawnChildFromBreeding(world, other, (AgeableMob) null, result.getExperience()); // Paper - Add EntityFertilizeEggEvent event
                if (this.spawnAtLocation(world, entityitem) != null) { // Paper - Call EntityDropItemEvent
        """);
        source.replace("before Sniffer/spawnChildFromBreeding(ServerLevel, Animal)/call addFreshEntity", "tail Sniffer/spawnChildFromBreeding(ServerLevel, Animal)",
        //?} else {
        /*source.replace("before Sniffer/spawnChildFromBreeding(ServerLevel, Animal)/type_cast", "before Sniffer/spawnChildFromBreeding(ServerLevel, Animal)/plus", """
                this.finalizeSpawnChildFromBreeding(world, other, (AgeableMob) null, result.getExperience()); // Paper - Add EntityFertilizeEggEvent event
                if (this.spawnAtLocation(entityitem) != null) { // Paper - Call EntityDropItemEvent
        """);
        source.replace("after Sniffer/spawnChildFromBreeding(ServerLevel, Animal)/plus", "tail Sniffer/spawnChildFromBreeding(ServerLevel, Animal)",
        *///?}
            """
                } // Paper - Call EntityDropItemEvent
        """);
    }
}
