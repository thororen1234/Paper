package io.papermc.paper.transforms.net.minecraft.world.level.block.entity.trialspawner;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TrialSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after TrialSpawner/spawnMob(ServerLevel, BlockPos)/if [8/12]", "before TrialSpawner/spawnMob(ServerLevel, BlockPos)/call isCancelled", """

                                    entity.spawnedViaMobSpawner = true; // Paper
                                    entity.spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.TRIAL_SPAWNER; // Paper - Entity#getEntitySpawnReason
                                    // CraftBukkit start
        """);
    }
}
