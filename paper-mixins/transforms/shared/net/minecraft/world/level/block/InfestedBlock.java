package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InfestedBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("InfestedBlock/spawnInfestation(ServerLevel, BlockPos)/call addFreshEntity", """
                    level.addFreshEntity(silverfish, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.SILVERFISH_BLOCK); // CraftBukkit - add SpawnReason
        """);
    }
}
