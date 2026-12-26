package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SummonCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SummonCommand/createEntity(CommandSourceStack, Holder.Reference<EntityType<?>>, Vec3, CompoundTag, boolean)/access x", """
                        entity1.spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.COMMAND; // Paper - Entity#getEntitySpawnReason
        """);
        source.replace("SummonCommand/createEntity(CommandSourceStack, Holder.Reference<EntityType<?>>, Vec3, CompoundTag, boolean)/call tryAddFreshEntityWithPassengers", """
                        if (!level.tryAddFreshEntityWithPassengers(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.COMMAND)) { // CraftBukkit - pass a spawn reason of "COMMAND"
        """);
    }
}
