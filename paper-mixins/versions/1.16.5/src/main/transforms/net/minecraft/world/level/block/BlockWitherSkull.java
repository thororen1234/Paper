package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockWitherSkull implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockWitherSkull", """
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
        source.replace("before BlockWitherSkull/a(World, BlockPosition, TileEntitySkull)/call getBlockData", "after BlockWitherSkull/a(World, BlockPosition, TileEntitySkull)/call triggerEffect", """
                                    blockList.setTypeAndData(shapedetectorblock.getPosition(), Blocks.AIR.getBlockData(), 2); // CraftBukkit
                                    // world.triggerEffect(2001, shapedetectorblock.getPosition(), Block.getCombinedId(shapedetectorblock.a())); // CraftBukkit
        """);
        source.insert("before BlockWitherSkull/a(World, BlockPosition, TileEntitySkull)/call g", """
                            // CraftBukkit start
                            if (!world.addEntity(entitywither, SpawnReason.BUILD_WITHER)) {
                                return;
                            }
                            for (BlockPosition pos : blockList.getBlocks()) {
                                world.triggerEffect(2001, pos, Block.getCombinedId(world.getType(pos)));
                            }
                            blockList.updateList();
                            // CraftBukkit end
        """);
        source.replace("BlockWitherSkull/a(World, BlockPosition, TileEntitySkull)/call addEntity", """
                            // world.addEntity(entitywither); // CraftBukkit - moved up
        """);
    }
}
