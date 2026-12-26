package io.papermc.paper.transforms.net.minecraft.world.entity.npc.wanderingtrader;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WanderingTraderSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WanderingTraderSpawner/<init>(SavedDataStorage)/access tickDelay", """
                this.tickDelay = Integer.MIN_VALUE; // Paper - Add Wandering Trader spawn rate config options
        """);
        source.insert("before WanderingTraderSpawner/tick(ServerLevel, boolean)/call get", """
                // Paper start - Add Wandering Trader spawn rate config options
                if (this.tickDelay == Integer.MIN_VALUE) {
                    this.tickDelay = level.paperConfig().entities.spawning.wanderingTrader.spawnMinuteLength;
                    WanderingTraderData data = this.getTraderData();
                    data.setSpawnDelay(level.paperConfig().entities.spawning.wanderingTrader.spawnDayLength);
                    data.setSpawnChance(level.paperConfig().entities.spawning.wanderingTrader.spawnChanceMin);
                }
        """);
        source.replace("before WanderingTraderSpawner/tick(ServerLevel, boolean)/prefix_decrement", "after WanderingTraderSpawner/tick(ServerLevel, boolean)/assignment", """
                    if (this.tickDelay - 1 <= 0) { // Paper - Prevent tickDelay going below 0
                        this.tickDelay = level.paperConfig().entities.spawning.wanderingTrader.spawnMinuteLength;
        """);
        source.replace("WanderingTraderSpawner/tick(ServerLevel, boolean)/call spawnDelay", """
                        int spawnDelay = data.spawnDelay() - level.paperConfig().entities.spawning.wanderingTrader.spawnMinuteLength;
        """);
        source.replace("WanderingTraderSpawner/tick(ServerLevel, boolean)/call setSpawnDelay [2/2]", """
                            data.setSpawnDelay(level.paperConfig().entities.spawning.wanderingTrader.spawnDayLength);
        """);
        if (source.version().equals("26.3")) {
            source.replace("WanderingTraderSpawner/tick(ServerLevel, boolean)/call clamp", """
                                int newSpawnChance = Mth.clamp(chanceToSpawn + level.paperConfig().entities.spawning.wanderingTrader.spawnChanceFailureIncrement, level.paperConfig().entities.spawning.wanderingTrader.spawnChanceMin, level.paperConfig().entities.spawning.wanderingTrader.spawnChanceMax);
            """);
        } else {
            source.replace("WanderingTraderSpawner/tick(ServerLevel, boolean)/call clamp", """
                                int newSpawnChance = Math.clamp(chanceToSpawn + level.paperConfig().entities.spawning.wanderingTrader.spawnChanceFailureIncrement, level.paperConfig().entities.spawning.wanderingTrader.spawnChanceMin, level.paperConfig().entities.spawning.wanderingTrader.spawnChanceMax);
            """);
        }
        source.replace("WanderingTraderSpawner/tick(ServerLevel, boolean)/call setSpawnChance [2/2]", """
                                    data.setSpawnChance(level.paperConfig().entities.spawning.wanderingTrader.spawnChanceMin);
                                    // Paper end - Add Wandering Trader spawn rate config options
        """);
        source.replace("after WanderingTraderSpawner/tick(ServerLevel, boolean)/if [3/5]", "after WanderingTraderSpawner/tick(ServerLevel, boolean)/if [2/5]", """
                    } else { this.tickDelay--; } // Paper - Prevent tickDelay going below 0
        """);
        source.replace("WanderingTraderSpawner/spawn(ServerLevel)/call spawn", """
                    WanderingTrader trader = EntityTypes.WANDERING_TRADER.spawn(level, wanderingTrader -> wanderingTrader.setDespawnDelay(48000), spawnPosition, EntitySpawnReason.EVENT, false, false, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL); // CraftBukkit // Paper - set despawnTimer before spawn events called
        """);
        source.replace("WanderingTraderSpawner/spawn(ServerLevel)/call setDespawnDelay", """
                        // trader.setDespawnDelay(48000); // Paper - moved above, modifiable by plugins on CreatureSpawnEvent
        """);
        source.replace("WanderingTraderSpawner/tryToSpawnLlamaFor(ServerLevel, WanderingTrader, int)/call spawn", """
                    TraderLlama llama = EntityTypes.TRADER_LLAMA.spawn(level, spawnPosition, EntitySpawnReason.EVENT, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL); // CraftBukkit
        """);
    }
}
