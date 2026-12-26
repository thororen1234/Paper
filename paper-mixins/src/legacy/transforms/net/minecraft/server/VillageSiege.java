package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VillageSiege implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package",
        //? if >= 1.9.4 {
            """

        import com.destroystokyo.paper.exception.ServerInternalException;
        """);
        //?} else {
        /*    """

        import org.github.paperspigot.exception.ServerInternalException;
        """);
        *///?}
        source.insert("after VillageSiege/c()/call printStackTrace", """
                        ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.replace("after VillageSiege/c()/multiply", "after VillageSiege/c()/call addEntity", """
                    this.a.addEntity(entityzombie, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.VILLAGE_INVASION); // CraftBukkit
        """);
    }
}
