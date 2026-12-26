package io.papermc.paper.transforms.net.minecraft.world.level.block.entity.trialspawner;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TrialSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TrialSpawner/spawnMob(ServerLevel, BlockPos)/call tryAddFreshEntityWithPassengers", """
                                    entity.spawnedViaMobSpawner = true; // Paper
                                    entity.spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.TRIAL_SPAWNER; // Paper - Entity#getEntitySpawnReason
                                    // CraftBukkit start
                                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callTrialSpawnerSpawnEvent(entity, pos).isCancelled()) {
                                        return Optional.empty();
                                    }
                                    if (!level.tryAddFreshEntityWithPassengers(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.TRIAL_SPAWNER)) {
                                        // CraftBukkit end
        """);
        source.insert("before TrialSpawner/ejectReward(ServerLevel, BlockPos, ResourceKey<LootTable>)/itemStack", """
                    // CraftBukkit start
                    org.bukkit.event.block.BlockDispenseLootEvent spawnerDispenseLootEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callBlockDispenseLootEvent(
                        level,
                        pos,
                        null,
                        randomItems
                    );
                    if (spawnerDispenseLootEvent.isCancelled()) {
                        return;
                    }

                    randomItems = new ObjectArrayList<>(spawnerDispenseLootEvent.getDispensedLoot().stream().map(org.bukkit.craftbukkit.inventory.CraftItemStack::asNMSCopy).toList());
                    // CraftBukkit end
        """);
        source.replace("head TrialSpawner/overrideEntityToSpawn(EntityType<?>, Level)", "after TrialSpawner/overrideEntityToSpawn(EntityType<?>, Level)/call reset", """
                this.data.reset(this); // Paper - Fix TrialSpawner forgets assigned mob; MC-273635
        """);
    }
}
