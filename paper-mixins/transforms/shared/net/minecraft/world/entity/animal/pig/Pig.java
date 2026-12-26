package io.papermc.paper.transforms.net.minecraft.world.entity.animal.pig;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Pig implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Pig/thunderHit(ServerLevel, LightningBolt)/call setPersistenceRequired", "after Pig/thunderHit(ServerLevel, LightningBolt)/call convertTo", """
                        // CraftBukkit start
                    }, null, null);
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callPigZapEvent(this, lightningBolt, zombifiedPiglin).isCancelled()) {
                        return;
                    }
                    level.addFreshEntity(zombifiedPiglin, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.LIGHTNING);
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.TRANSFORMATION); // CraftBukkit - add Bukkit remove cause
                    // CraftBukkit end
        """);
    }
}
