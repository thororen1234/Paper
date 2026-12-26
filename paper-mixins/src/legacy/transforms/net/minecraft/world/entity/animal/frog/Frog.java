package io.papermc.paper.transforms.net.minecraft.world.entity.animal.frog;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Frog implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "head Frog/spawnChildFromBreeding(ServerLevel, Animal)/block", "after Frog/spawnChildFromBreeding(ServerLevel, Animal)/use other",
            //?} else {
            /*"head Frog/spawnChildFromBreeding(ServerLevel, Animal)/block", "after Frog/spawnChildFromBreeding(ServerLevel, Animal)/null_literal",
            *///?}
            """
                // Paper start - Add EntityFertilizeEggEvent event
                final io.papermc.paper.event.entity.EntityFertilizeEggEvent result = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityFertilizeEggEvent(this, other);
                if (result.isCancelled()) return;

                this.finalizeSpawnChildFromBreeding(world, other, null, result.getExperience()); // Paper - use craftbukkit call that takes experience amount
                // Paper end - Add EntityFertilizeEggEvent event
        """);
    }
}
