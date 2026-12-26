package io.papermc.paper.transforms.net.minecraft.world.entity.ai.village;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VillageSiege implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import com.destroystokyo.paper.exception.ServerInternalException;
        """);
        source.insert(
            //? if >= 1.17.1 {
            "before VillageSiege/trySpawn(ServerLevel)/return",
            //?} else {
            /*"before VillageSiege/b(WorldServer)/return",
            *///?}
            """
                        ServerInternalException.reportInternalException(exception); // Paper
        """);
        //? if < 1.17.1 {
        /*source.replace("after VillageSiege/b(WorldServer)/multiply", "after VillageSiege/b(WorldServer)/call addAllEntities", """
                    worldserver.addAllEntities(entityzombie, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.VILLAGE_INVASION); // CraftBukkit
        """);
        *///?}
    }
}
