package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VillagerMakeLove implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("before VillagerMakeLove/breed(ServerLevel, Villager, Villager)/call setAge [1/3]", "after VillagerMakeLove/breed(ServerLevel, Villager, Villager)/call setAge [2/3]", """
                    // Paper - Move age setting down
            """);
        } else {
            source.replace("before VillagerMakeLove/breed(ServerLevel, Villager, Villager)/call setAge [1/3]", "before VillagerMakeLove/breed(ServerLevel, Villager, Villager)/use AgeableMob", """
                    // Paper - Move age setting down
            """);
        }
        source.replace("VillagerMakeLove/breed(ServerLevel, Villager, Villager)/call addFreshEntityWithPassengers", """
                // CraftBukkit start - call EntityBreedEvent
                if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityBreedEvent(child, source, target, null, null, 0).isCancelled()) {
                    return Optional.empty();
                }
                source.setAge(6000);
                target.setAge(6000);
                level.addFreshEntityWithPassengers(child, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BREEDING);
                // CraftBukkit end - call EntityBreedEvent
        """);
    }
}
