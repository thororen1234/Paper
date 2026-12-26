package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerLevelAccessor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerLevelAccessor/addFreshEntityWithPassengers(Entity)/call forEach", """
                // CraftBukkit start
                this.addFreshEntityWithPassengers(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT);
        """);
        source.insert("after ServerLevelAccessor/addFreshEntityWithPassengers(Entity)", """

            default void addFreshEntityWithPassengers(Entity entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason reason) {
                entity.getSelfAndPassengers().forEach((e) -> this.addFreshEntity(e, reason));
            }

            @Override
            default ServerLevel getMinecraftWorld() {
                return this.getLevel();
            }
            // CraftBukkit end
        """);
    }
}
