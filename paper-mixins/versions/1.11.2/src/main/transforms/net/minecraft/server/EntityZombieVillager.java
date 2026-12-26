package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityZombieVillager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntityZombieVillager/conversionTime", """
            private int lastTick = MinecraftServer.currentTick; // CraftBukkit - add field
        """);
        source.insert("after EntityZombieVillager/A_()/i", """
                    // CraftBukkit start - Use wall time instead of ticks for villager conversion
                    int elapsedTicks = MinecraftServer.currentTick - this.lastTick;
                    this.lastTick = MinecraftServer.currentTick;
                    i *= elapsedTicks;
                    // CraftBukkit end
        """);
        source.replace("EntityZombieVillager/dp()/call addEntity", """
                this.world.addEntity(entityvillager, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CURED); // CraftBukkit - add SpawnReason
        """);
    }
}
