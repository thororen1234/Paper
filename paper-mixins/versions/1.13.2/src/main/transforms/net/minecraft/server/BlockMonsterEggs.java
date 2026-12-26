package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockMonsterEggs implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Random", """

        import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason; // CraftBukkit
        """);
        source.replace("after BlockMonsterEggs/dropNaturally(IBlockData, World, BlockPosition, float, int)/parenthesized", "after BlockMonsterEggs/dropNaturally(IBlockData, World, BlockPosition, float, int)/entitysilverfish", """
                    EntitySilverfish entitysilverfish = EntityTypes.SILVERFISH.create(world); // Paper
        """);
        source.replace("after BlockMonsterEggs/dropNaturally(IBlockData, World, BlockPosition, float, int)/plus", "after BlockMonsterEggs/dropNaturally(IBlockData, World, BlockPosition, float, int)/call addEntity", """
                    world.addEntity(entitysilverfish, SpawnReason.SILVERFISH_BLOCK); // CraftBukkit - add SpawnReason
        """);
    }
}
