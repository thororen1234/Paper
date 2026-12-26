package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SummonCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "after SummonCommand/createEntity(CommandSourceStack, Holder.Reference<EntityType<?>>, Vec3, CompoundTag, boolean)/access x",
            //?} else {
            /*"after SummonCommand/createEntity(CommandSourceStack, Holder.Reference<EntityType<?>>, Vec3, CompoundTag, boolean)/call moveTo",
            *///?}
            """
                        entity1.spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.COMMAND; // Paper - Entity#getEntitySpawnReason
        """);
    }
}
