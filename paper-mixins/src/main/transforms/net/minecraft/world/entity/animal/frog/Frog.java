package io.papermc.paper.transforms.net.minecraft.world.entity.animal.frog;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Frog implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Frog/spawnChildFromBreeding(ServerLevel, Animal)/call finalizeSpawnChildFromBreeding", """
                // Paper start - Add EntityFertilizeEggEvent event
                final io.papermc.paper.event.entity.EntityFertilizeEggEvent result = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityFertilizeEggEvent(this, partner);
                if (result.isCancelled()) return;

                this.finalizeSpawnChildFromBreeding(level, partner, null, result.getExperience()); // Paper - use craftbukkit call that takes experience amount
                // Paper end - Add EntityFertilizeEggEvent event
        """);
    }
}
