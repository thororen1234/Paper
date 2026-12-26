package io.papermc.paper.transforms.net.minecraft.world.entity.npc;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WanderingTraderSpawner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before WanderingTraderSpawner/<init>(ServerLevelData)/access tickDelay", "after WanderingTraderSpawner/<init>(ServerLevelData)/if", """
                // Paper start
                this.tickDelay = Integer.MIN_VALUE;
                //this.spawnDelay = properties.getWanderingTraderSpawnDelay(); // Paper - This value is read from the world file only for the first spawn, after which vanilla uses a hardcoded value
                //this.spawnChance = properties.getWanderingTraderSpawnChance(); // Paper - This value is read from the world file only for the first spawn, after which vanilla uses a hardcoded value
                //if (this.spawnDelay == 0 && this.spawnChance == 0) {
                //    this.spawnDelay = 24000;
                //    properties.setWanderingTraderSpawnDelay(this.spawnDelay);
                //    this.spawnChance = 25;
                //    properties.setWanderingTraderSpawnChance(this.spawnChance);
                //}
                // Paper end
        """);
        source.insert("after WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/world", """
                // Paper start
                if (this.tickDelay == Integer.MIN_VALUE) {
                    this.tickDelay = world.paperConfig.wanderingTraderSpawnMinuteTicks;
                    this.spawnDelay = world.paperConfig.wanderingTraderSpawnDayTicks;
                    this.spawnChance = world.paperConfig.wanderingTraderSpawnChanceMin;
                }
        """);
        source.replace("WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/prefix_decrement", """
                } else if (this.tickDelay - 1 > 0) {
                    this.tickDelay = this.tickDelay - 1;
        """);
        source.replace("head WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/block [4/11]", "after WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/call setWanderingTraderSpawnDelay", """
                    this.tickDelay = world.paperConfig.wanderingTraderSpawnMinuteTicks;
                    this.spawnDelay = this.spawnDelay - world.paperConfig.wanderingTraderSpawnMinuteTicks;
                    //this.serverLevelData.setWanderingTraderSpawnDelay(this.spawnDelay); // Paper - We don't need to save this value to disk if it gets set back to a hardcoded value anyways
        """);
        source.replace("head WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/block [6/11]", "before WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/access RULE_DOMOBSPAWNING", """
                        this.spawnDelay = world.paperConfig.wanderingTraderSpawnDayTicks;
        """);
        source.replace("before WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/plus", "before WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/call nextInt", """
                            this.spawnChance = Mth.clamp(i + world.paperConfig.wanderingTraderSpawnChanceFailureIncrement, world.paperConfig.wanderingTraderSpawnChanceMin, world.paperConfig.wanderingTraderSpawnChanceMax);
                            //this.serverLevelData.setWanderingTraderSpawnChance(this.spawnChance); // Paper - We don't need to save this value to disk if it gets set back to a hardcoded value anyways
        """);
        source.replace("after WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/call spawn", "before WanderingTraderSpawner/tick(ServerLevel, boolean, boolean)/return [6/7]", """
                                this.spawnChance = world.paperConfig.wanderingTraderSpawnChanceMin;
                                // Paper end
        """);
        //? if >= 1.18.2 {
        source.replace("WanderingTraderSpawner/spawn(ServerLevel)/call spawn", """
                        WanderingTrader entityvillagertrader = (WanderingTrader) EntityType.WANDERING_TRADER.spawn(world, (CompoundTag) null, (Component) null, (Player) null, blockposition2, MobSpawnType.EVENT, false, false, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL, trader -> trader.setDespawnDelay(48000)); // CraftBukkit // Paper - set despawnTimer before spawn events called
        """);
        //?} else {
        /*source.replace("WanderingTraderSpawner/spawn(ServerLevel)/call spawnCreature", """
                        WanderingTrader entityvillagertrader = EntityType.WANDERING_TRADER.spawnCreature(world, null, null, null, blockposition2, MobSpawnType.EVENT, false, false, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL, trader -> trader.setDespawnDelay(48000)); // CraftBukkit // Paper - set despawnTimer before spawn events called
        """);
        *///?}
    }
}
