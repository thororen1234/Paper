package io.papermc.paper.transforms.net.minecraft.world.entity.npc;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WanderingTraderSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before WanderingTraderSpawner/<init>(ServerLevelData)/access tickDelay", "after WanderingTraderSpawner/<init>(ServerLevelData)/if", """
                // Paper start - Add Wandering Trader spawn rate config options
                this.tickDelay = Integer.MIN_VALUE;
                //this.spawnDelay = properties.getWanderingTraderSpawnDelay(); // Paper - This value is read from the world file only for the first spawn, after which vanilla uses a hardcoded value
                //this.spawnChance = properties.getWanderingTraderSpawnChance(); // Paper - This value is read from the world file only for the first spawn, after which vanilla uses a hardcoded value
                //if (this.spawnDelay == 0 && this.spawnChance == 0) {
                //    this.spawnDelay = 24000;
                //    properties.setWanderingTraderSpawnDelay(this.spawnDelay);
                //    this.spawnChance = 25;
                //    properties.setWanderingTraderSpawnChance(this.spawnChance);
                //}
                // Paper end - Add Wandering Trader spawn rate config options
        """);
        source.insert(
            //? if >= 1.21.3 {
            "before WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/access RULE_DO_TRADER_SPAWNING",
            //?} else {
            /*"after WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/world",
            *///?}
            """
                // Paper start - Add Wandering Trader spawn rate config options
                if (this.tickDelay == Integer.MIN_VALUE) {
                    this.tickDelay = world.paperConfig().entities.spawning.wanderingTrader.spawnMinuteLength;
                    this.spawnDelay = world.paperConfig().entities.spawning.wanderingTrader.spawnDayLength;
                    this.spawnChance = world.paperConfig().entities.spawning.wanderingTrader.spawnChanceMin;
                }
        """);
        source.replace("WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/prefix_decrement", """
                } else if (this.tickDelay - 1 > 0) {
                    this.tickDelay = this.tickDelay - 1;
        """);
        source.replace("head WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/block [4/11]", "after WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/call setWanderingTraderSpawnDelay", """
                    this.tickDelay = world.paperConfig().entities.spawning.wanderingTrader.spawnMinuteLength;
                    this.spawnDelay = this.spawnDelay - world.paperConfig().entities.spawning.wanderingTrader.spawnMinuteLength;
                    //this.serverLevelData.setWanderingTraderSpawnDelay(this.spawnDelay); // Paper - We don't need to save this value to disk if it gets set back to a hardcoded value anyways
        """);
        source.replace("head WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/block [6/11]", "before WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/access RULE_DOMOBSPAWNING", """
                        this.spawnDelay = world.paperConfig().entities.spawning.wanderingTrader.spawnDayLength;
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/plus", "after WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/call setWanderingTraderSpawnChance",
            //?} else {
            /*"before WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/plus", "before WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/call nextInt",
            *///?}
            """
                            // this.serverLevelData.setWanderingTraderSpawnChance(this.spawnChance); // Paper - We don't need to save this value to disk if it gets set back to a hardcoded value anyways
                            this.spawnChance = Mth.clamp(i + world.paperConfig().entities.spawning.wanderingTrader.spawnChanceFailureIncrement, world.paperConfig().entities.spawning.wanderingTrader.spawnChanceMin, world.paperConfig().entities.spawning.wanderingTrader.spawnChanceMax);
        """);
        source.replace(
            //? if >= 1.21.3 {
            "after WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/call spawn", "after WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/assignment [4/4]",
            //?} else {
            /*"after WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/call spawn", "before WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/return [6/7]",
            *///?}
            """
                                this.spawnChance = world.paperConfig().entities.spawning.wanderingTrader.spawnChanceMin;
                                // Paper end - Add Wandering Trader spawn rate config options
        """);
        //? if >= 1.21.3 {
        source.replace("WanderingTraderSpawner/spawn(ServerLevel)/use org", """
                        WanderingTrader entityvillagertrader = (WanderingTrader) EntityType.WANDERING_TRADER.spawn(world, trader -> trader.setDespawnDelay(48000), blockposition2, EntitySpawnReason.EVENT, false, false, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL); // CraftBukkit // Paper - set despawnTimer before spawn events called
        """);
        //?} else if >= 1.20.6 {
        /*source.replace("WanderingTraderSpawner/spawn(ServerLevel)/call spawn", """
                        WanderingTrader entityvillagertrader = (WanderingTrader) EntityType.WANDERING_TRADER.spawn(world, trader -> trader.setDespawnDelay(48000), blockposition2, MobSpawnType.EVENT, false, false, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL); // CraftBukkit // Paper - set despawnTimer before spawn events called
        """);
        *///?} else {
        /*source.replace("WanderingTraderSpawner/spawn(ServerLevel)/call spawn", """
                        WanderingTrader entityvillagertrader = (WanderingTrader) EntityType.WANDERING_TRADER.spawn(world, null, trader -> trader.setDespawnDelay(48000), blockposition2, MobSpawnType.EVENT, false, false, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL); // CraftBukkit // Paper - set despawnTimer before spawn events called
        """);
        *///?}
    }
}
