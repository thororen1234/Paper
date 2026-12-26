package io.papermc.paper.transforms.net.minecraft.world.entity.npc;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MobSpawnerTrader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after MobSpawnerTrader/b", "after MobSpawnerTrader/e", """
            private int c; public final int getMinuteTimer() { return this.c; } public final void setMinuteTimer(int x) { this.c = x; } // Paper - OBFHELPER
            private int d; public final int getDayTimer() { return this.d; } public final void setDayTimer(int x) { this.d = x; } // Paper - OBFHELPER
            private int e; public final int getSpawnChance() { return this.e; } public final void setSpawnChance(int x) { this.e = x; } // Paper - OBFHELPER
        """);
        source.replace("after MobSpawnerTrader/<init>(IWorldDataServer)/access b", "after MobSpawnerTrader/<init>(IWorldDataServer)/if", """
                // Paper start
                this.setMinuteTimer(Integer.MIN_VALUE);
                //this.d = iworlddataserver.v(); // Paper - This value is read from the world file only for the first spawn, after which vanilla uses a hardcoded value
                //this.e = iworlddataserver.w(); // Paper - This value is read from the world file only for the first spawn, after which vanilla uses a hardcoded value
                //if (this.d == 0 && this.e == 0) {
                //    this.d = 24000;
                //    iworlddataserver.g(this.d);
                //    this.e = 25;
                //    iworlddataserver.h(this.e);
                //}
                // Paper end
        """);
        source.insert("after MobSpawnerTrader/a(WorldServer, boolean, boolean)/flag", """
                // Paper start
                if (this.getMinuteTimer() == Integer.MIN_VALUE) {
                    this.setMinuteTimer(worldserver.paperConfig.wanderingTraderSpawnMinuteTicks);
                    this.setDayTimer(worldserver.paperConfig.wanderingTraderSpawnDayTicks);
                    this.setSpawnChance(worldserver.paperConfig.wanderingTraderSpawnChanceMin);
                }
        """);
        source.replace("MobSpawnerTrader/a(WorldServer, boolean, boolean)/prefix_decrement", """
                } else if (this.getMinuteTimer() - 1 > 0) {
                    this.setMinuteTimer(this.getMinuteTimer() - 1);
        """);
        source.replace("head MobSpawnerTrader/a(WorldServer, boolean, boolean)/block [4/11]", "head MobSpawnerTrader/a(WorldServer, boolean, boolean)/block [5/11]", """
                    this.setMinuteTimer(worldserver.paperConfig.wanderingTraderSpawnMinuteTicks);
                    this.setDayTimer(getDayTimer() - worldserver.paperConfig.wanderingTraderSpawnMinuteTicks);
                    //this.b.g(this.d); // Paper - We don't need to save this value to disk if it gets set back to a hardcoded value anyways
                    if (this.getDayTimer() > 0) {
        """);
        source.replace("head MobSpawnerTrader/a(WorldServer, boolean, boolean)/block [6/11]", "before MobSpawnerTrader/a(WorldServer, boolean, boolean)/access DO_MOB_SPAWNING", """
                        this.setDayTimer(worldserver.paperConfig.wanderingTraderSpawnDayTicks);
        """);
        source.replace("MobSpawnerTrader/a(WorldServer, boolean, boolean)/i", """
                            int i = this.getSpawnChance();
        """);
        source.replace("before MobSpawnerTrader/a(WorldServer, boolean, boolean)/plus", "after MobSpawnerTrader/a(WorldServer, boolean, boolean)/call h", """
                            this.setSpawnChance(MathHelper.clamp(i + worldserver.paperConfig.wanderingTraderSpawnChanceFailureIncrement, worldserver.paperConfig.wanderingTraderSpawnChanceMin, worldserver.paperConfig.wanderingTraderSpawnChanceMax));
                            //this.b.h(this.e); // Paper - We don't need to save this value to disk if it gets set back to a hardcoded value anyways
        """);
        source.replace("after MobSpawnerTrader/a(WorldServer, boolean, boolean)/call a", "before MobSpawnerTrader/a(WorldServer, boolean, boolean)/return [6/7]", """
                                this.setSpawnChance(worldserver.paperConfig.wanderingTraderSpawnChanceMin);
                                // Paper end
        """);
        source.replace("MobSpawnerTrader/a(WorldServer)/call spawnCreature", """
                        EntityVillagerTrader entityvillagertrader = EntityTypes.WANDERING_TRADER.spawnCreature(worldserver, null, null, null, blockposition2, EnumMobSpawn.EVENT, false, false, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL, trader -> trader.setDespawnDelay(48000)); // CraftBukkit // Paper - set despawnTimer before spawn events called
        """);
        source.replace("after MobSpawnerTrader/a(WorldServer)/call getUniqueID", "before MobSpawnerTrader/a(WorldServer)/call g", """
                            // entityvillagertrader.setDespawnDelay(48000); // CraftBukkit - moved to EntityVillagerTrader constructor. This lets the value be modified by plugins on CreatureSpawnEvent
        """);
        source.replace("MobSpawnerTrader/a(WorldServer, EntityVillagerTrader, int)/entityllamatrader", """
                    EntityLlamaTrader entityllamatrader = (EntityLlamaTrader) EntityTypes.TRADER_LLAMA.spawnCreature(worldserver, (NBTTagCompound) null, (IChatBaseComponent) null, (EntityHuman) null, blockposition, EnumMobSpawn.EVENT, false, false, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.NATURAL); // CraftBukkit
        """);
    }
}
