package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockMonsterEggs implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access IBlockData", """

        import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason; // CraftBukkit
        """);
        source.replace("after BlockMonsterEggs/a(WorldServer, BlockPosition)/plus", "after BlockMonsterEggs/a(WorldServer, BlockPosition)/call addEntity", """
                worldserver.addEntity(entitysilverfish, SpawnReason.SILVERFISH_BLOCK); // CraftBukkit - add SpawnReason
        """);
    }
}
