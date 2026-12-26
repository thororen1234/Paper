package io.papermc.paper.transforms.net.minecraft.world.entity.npc;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WanderingTraderSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before WanderingTraderSpawner/<init>(ServerLevelData)/access tickDelay", "tail WanderingTraderSpawner/<init>(ServerLevelData)", """
                // Paper start - Add Wandering Trader spawn rate config options
                this.tickDelay = Integer.MIN_VALUE;
                // this.spawnDelay = serverLevelData.getWanderingTraderSpawnDelay();
                // this.spawnChance = serverLevelData.getWanderingTraderSpawnChance();
                // if (this.spawnDelay == 0 && this.spawnChance == 0) {
                //     this.spawnDelay = 24000;
                //     serverLevelData.setWanderingTraderSpawnDelay(this.spawnDelay);
                //     this.spawnChance = 25;
                //     serverLevelData.setWanderingTraderSpawnChance(this.spawnChance);
                // }
                // Paper end - Add Wandering Trader spawn rate config options
        """);
        source.insert("before WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/access RULE_DO_TRADER_SPAWNING", """
                // Paper start - Add Wandering Trader spawn rate config options
                if (this.tickDelay == Integer.MIN_VALUE) {
                    this.tickDelay = level.paperConfig().entities.spawning.wanderingTrader.spawnMinuteLength;
                    this.spawnDelay = level.paperConfig().entities.spawning.wanderingTrader.spawnDayLength;
                    this.spawnChance = level.paperConfig().entities.spawning.wanderingTrader.spawnChanceMin;
                }
        """);
        source.replace("WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/prefix_decrement", """
                } else if (--this.tickDelay - 1 > 0) {
                    this.tickDelay = this.tickDelay - 1;
        """);
        source.replace("head WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/block [4/11]", "after WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/call setWanderingTraderSpawnDelay", """
                    this.tickDelay = level.paperConfig().entities.spawning.wanderingTrader.spawnMinuteLength;
                    this.spawnDelay = this.spawnDelay - level.paperConfig().entities.spawning.wanderingTrader.spawnMinuteLength;
                    //this.serverLevelData.setWanderingTraderSpawnDelay(this.spawnDelay); // Paper - We don't need to save this value to disk if it gets set back to a hardcoded value anyways
        """);
        source.replace("head WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/block [6/11]", "before WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/access RULE_DOMOBSPAWNING", """
                        this.spawnDelay = level.paperConfig().entities.spawning.wanderingTrader.spawnDayLength;
        """);
        source.replace("before WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/plus", "after WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/call setWanderingTraderSpawnChance", """
                            this.spawnChance = Mth.clamp(this.spawnChance + level.paperConfig().entities.spawning.wanderingTrader.spawnChanceFailureIncrement, level.paperConfig().entities.spawning.wanderingTrader.spawnChanceMin, level.paperConfig().entities.spawning.wanderingTrader.spawnChanceMax);
                            //this.serverLevelData.setWanderingTraderSpawnChance(this.spawnChance); // Paper - We don't need to save this value to disk if it gets set back to a hardcoded value anyways
        """);
        source.replace("after WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/call spawn", "after WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/assignment [4/4]", """
                                this.spawnChance = level.paperConfig().entities.spawning.wanderingTrader.spawnChanceMin;
                                // Paper end - Add Wandering Trader spawn rate config options
        """);
        source.replace("WanderingTraderSpawner/spawn(ServerLevel)/call spawn", """
                        WanderingTrader wanderingTrader = EntityType.WANDERING_TRADER.spawn(serverLevel, trader -> trader.setDespawnDelay(48000), blockPos2, EntitySpawnReason.EVENT, false, false, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL); // CraftBukkit // Paper - set despawnTimer before spawn events called
        """);
        source.replace("WanderingTraderSpawner/spawn(ServerLevel)/call setDespawnDelay", """
                            // wanderingTrader.setDespawnDelay(48000); // Paper - moved above, modifiable by plugins on CreatureSpawnEvent
        """);
        source.replace("WanderingTraderSpawner/tryToSpawnLlamaFor(ServerLevel, WanderingTrader, int)/call spawn", """
                    TraderLlama traderLlama = EntityType.TRADER_LLAMA.spawn(serverLevel, blockPos, EntitySpawnReason.EVENT, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL); // CraftBukkit
        """);
    }
}
