package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VillageSiege implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import com.destroystokyo.paper.exception.ServerInternalException;
        """);
        source.insert("before VillageSiege/b(WorldServer)/return", """
                        ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.replace("after VillageSiege/b(WorldServer)/multiply", "after VillageSiege/b(WorldServer)/call addEntity", """
                    worldserver.addEntity(entityzombie, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.VILLAGE_INVASION); // CraftBukkit
        """);
    }
}
