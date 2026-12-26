package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegionLimitedWorldAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after RegionLimitedWorldAccess/<init>(ProtoChunk[], int, int, int, int, World)/use j", "before RegionLimitedWorldAccess/<init>(ProtoChunk[], int, int, int, int, World)/call getSeed", """
                this.g = world.regionLimited(this); // Paper
        """);
        source.insert("before RegionLimitedWorldAccess/addEntity(Entity)", """
            // CraftBukkit start
        """);
        source.insert("head RegionLimitedWorldAccess/addEntity(Entity)", """
                return addEntity(entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.DEFAULT);
            }

            @Override
            public boolean addEntity(Entity entity, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason reason) {
                // CraftBukkit end
        """);
    }
}
