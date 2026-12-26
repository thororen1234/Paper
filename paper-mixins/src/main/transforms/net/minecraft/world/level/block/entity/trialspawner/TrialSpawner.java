package io.papermc.paper.transforms.net.minecraft.world.level.block.entity.trialspawner;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TrialSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TrialSpawner/spawnMob(ServerLevel, BlockPos)/call tryAddFreshEntityWithPassengers", """
                    // Paper start - TrialSpawnerSpawnEvent + SpawnReason
                    entity.spawnedViaMobSpawner = true; // Mark entity as spawned via spawner
                    entity.spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.TRIAL_SPAWNER; // Paper - Entity#getEntitySpawnReason
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callTrialSpawnerSpawnEvent(entity, spawnerPos).isCancelled()) {
                        return Optional.empty();
                    }
                    if (!level.tryAddFreshEntityWithPassengers(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.TRIAL_SPAWNER)) {
                        // Paper end - TrialSpawnerSpawnEvent + SpawnReason
        """);
        source.insert("before TrialSpawner/ejectReward(ServerLevel, BlockPos, ResourceKey<LootTable>)/item", """
                    // CraftBukkit start
                    org.bukkit.event.block.BlockDispenseLootEvent spawnerDispenseLootEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callBlockDispenseLootEvent(
                        level,
                        pos,
                        null,
                        lootDrops,
                        lootTable
                    );
                    if (spawnerDispenseLootEvent.isCancelled()) {
                        return;
                    }

                    lootDrops = new ObjectArrayList<>(spawnerDispenseLootEvent.getDispensedLoot().stream().map(org.bukkit.craftbukkit.inventory.CraftItemStack::asNMSCopy).toList());
                    // CraftBukkit end
        """);
        source.insert("after TrialSpawner/FullConfig/overrideEntityData(TypedEntityData<EntityType<?>>)", """

                // Paper start - trial spawner API - withers
                public TrialSpawner.FullConfig overrideTargetCooldownLength(final int targetCooldownLength) {
                    return new TrialSpawner.FullConfig(
                        this.normal,
                        this.ominous,
                        targetCooldownLength,
                        this.requiredPlayerRange
                    );
                }

                public TrialSpawner.FullConfig overrideRequiredPlayerRange(final int requiredPlayerRange) {
                    return new TrialSpawner.FullConfig(
                        this.normal,
                        this.ominous,
                        this.targetCooldownLength,
                        requiredPlayerRange
                    );
                }

                public TrialSpawner.FullConfig overrideConfigs(final Holder<TrialSpawnerConfig> normal, final Holder<TrialSpawnerConfig> ominous) {
                    return new TrialSpawner.FullConfig(
                        normal,
                        ominous,
                        this.targetCooldownLength,
                        this.requiredPlayerRange
                    );
                }
                // Paper end - trial spawner API - withers
        """);
    }
}
