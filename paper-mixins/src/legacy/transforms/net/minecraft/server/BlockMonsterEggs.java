package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockMonsterEggs implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason; // CraftBukkit
        """);
        source.replace("after BlockMonsterEggs/dropNaturally(World, BlockPosition, IBlockData, float, int)/plus", "after BlockMonsterEggs/dropNaturally(World, BlockPosition, IBlockData, float, int)/call addEntity", """
                    world.addEntity(entitysilverfish, SpawnReason.SILVERFISH_BLOCK); // CraftBukkit - add SpawnReason
        """);
    }
}
