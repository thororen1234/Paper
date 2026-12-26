package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Village implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Village/a(int)/call addEntity", """
                        this.a.addEntity(entityirongolem, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.VILLAGE_DEFENSE); // CraftBukkit
        """);
    }
}
