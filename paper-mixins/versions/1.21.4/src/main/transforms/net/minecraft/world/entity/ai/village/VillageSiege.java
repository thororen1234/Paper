package io.papermc.paper.transforms.net.minecraft.world.entity.ai.village;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VillageSiege implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before VillageSiege/trySpawn(ServerLevel)/return", """
                        com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(var5); // Paper - ServerExceptionEvent
        """);
        source.replace("VillageSiege/trySpawn(ServerLevel)/call addFreshEntityWithPassengers", """
                    level.addFreshEntityWithPassengers(zombie, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.VILLAGE_INVASION); // CraftBukkit
        """);
    }
}
