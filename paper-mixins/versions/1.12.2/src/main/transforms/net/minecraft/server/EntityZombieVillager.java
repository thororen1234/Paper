package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityZombieVillager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntityZombieVillager/by", """
            private int lastTick = MinecraftServer.currentTick; // CraftBukkit - add field
        """);
        source.replace("head EntityZombieVillager/B_()", "before EntityZombieVillager/B_()/i", """
                if (!this.world.isClientSide && this.isConverting() && this.isAlive()) { // CraftBukkit
        """);
        source.insert("after EntityZombieVillager/B_()/i", """
                    // CraftBukkit start - Use wall time instead of ticks for villager conversion
                    int elapsedTicks = MinecraftServer.currentTick - this.lastTick;
                    this.lastTick = MinecraftServer.currentTick;
                    i *= elapsedTicks;
                    // CraftBukkit end
        """);
        source.replace("before EntityZombieVillager/dt()/call addEntity", "before EntityZombieVillager/dt()/not_equal_to", """
                this.world.addEntity(entityvillager, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CURED); // CraftBukkit - add SpawnReason
        """);
    }
}
