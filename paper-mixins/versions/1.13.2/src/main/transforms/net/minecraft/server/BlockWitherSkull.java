package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockWitherSkull implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.util.BlockStateListPopulator;
        import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
        // CraftBukkit end
        """);
        source.insert("head BlockWitherSkull/a(World, BlockPosition, TileEntitySkull)", """
                if (world.captureBlockStates) return; // CraftBukkit
        """);
        source.insert("before BlockWitherSkull/a(World, BlockPosition, TileEntitySkull)/i", """
                        // CraftBukkit start - Use BlockStateListPopulator
                        BlockStateListPopulator blockList = new BlockStateListPopulator(world);
        """);
        source.replace("after BlockWitherSkull/a(World, BlockPosition, TileEntitySkull)/j", "after BlockWitherSkull/a(World, BlockPosition, TileEntitySkull)/call getBlockData", """
                                blockList.setTypeAndData(shapedetector_shapedetectorcollection.a(i, j, 0).getPosition(), Blocks.AIR.getBlockData(), 2); // CraftBukkit
        """);
        source.replace("BlockWitherSkull/a(World, BlockPosition, TileEntitySkull)/entitywither", """
                        EntityWither entitywither = EntityTypes.WITHER.create(world); // Paper
        """);
        source.insert("after BlockWitherSkull/a(World, BlockPosition, TileEntitySkull)/call l", """
                        // CraftBukkit start
                        if (!world.addEntity(entitywither, SpawnReason.BUILD_WITHER)) {
                            // Restore drop status from above
                            for (i = 0; i < 3; ++i) {
                                TileEntitySkull.setShouldDrop(world, shapedetector_shapedetectorcollection.a(i, 0, 0).getPosition(), true);
                            }
                            return;
                        }
                        blockList.updateList();
                        // CraftBukkit end
        """);
        source.replace("BlockWitherSkull/a(World, BlockPosition, TileEntitySkull)/call addEntity", """
                        // world.addEntity(entitywither); // CraftBukkit - moved up
        """);
    }
}
