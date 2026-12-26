package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VillagerMakeLove implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head VillagerMakeLove/breed(ServerLevel, Villager, Villager)/block [3/3]", "after VillagerMakeLove/breed(ServerLevel, Villager, Villager)/call setAge [2/3]", "");
        source.replace("VillagerMakeLove/breed(ServerLevel, Villager, Villager)/call addFreshEntityWithPassengers", """
                    // CraftBukkit start - call EntityBreedEvent
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityBreedEvent(breedOffspring, parent, partner, null, null, 0).isCancelled()) {
                        return Optional.empty();
                    }
                    // Move age setting down
                    parent.setAge(6000);
                    partner.setAge(6000);
                    level.addFreshEntityWithPassengers(breedOffspring, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BREEDING);
                    // CraftBukkit end
        """);
    }
}
