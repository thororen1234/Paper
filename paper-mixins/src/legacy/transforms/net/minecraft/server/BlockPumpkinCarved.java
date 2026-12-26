package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPumpkinCarved implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.util.BlockStateListPopulator;
        import org.bukkit.event.block.BlockRedstoneEvent;
        import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
        // CraftBukkit end
        """);
        source.insert("before BlockPumpkinCarved/a(World, BlockPosition)/if [1/2]", """
                BlockStateListPopulator blockList = new BlockStateListPopulator(world); // CraftBukkit - Use BlockStateListPopulator
        """);
        source.replace("before BlockPumpkinCarved/a(World, BlockPosition)/int_literal [3/16]", "tail BlockPumpkinCarved/a(World, BlockPosition)/block [3/12]", """
                        blockList.setTypeAndData(shapedetectorblock.getPosition(), Blocks.AIR.getBlockData(), 2); // CraftBukkit
                        // world.triggerEffect(2001, shapedetectorblock.getPosition(), Block.getCombinedId(shapedetectorblock.a())); // CraftBukkit
        """);
        source.replace("after BlockPumpkinCarved/a(World, BlockPosition)/use blockposition1", "before BlockPumpkinCarved/a(World, BlockPosition)/call g [1/2]", """
                    // CraftBukkit start
                    if (!world.addEntity(entitysnowman, SpawnReason.BUILD_SNOWMAN)) {
                        return;
                    }
                    for (BlockPosition pos : blockList.getBlocks()) {
                        world.triggerEffect(2001, pos, Block.getCombinedId(world.getType(pos)));
                    }
                    blockList.updateList();
                    // CraftBukkit end
        """);
        source.replace("before BlockPumpkinCarved/a(World, BlockPosition)/int_literal [11/16]", "tail BlockPumpkinCarved/a(World, BlockPosition)/block [9/12]", """
                                blockList.setTypeAndData(shapedetectorblock2.getPosition(), Blocks.AIR.getBlockData(), 2); // CraftBukkit
                                // world.triggerEffect(2001, shapedetectorblock2.getPosition(), Block.getCombinedId(shapedetectorblock2.a())); // CraftBukkit
        """);
        source.replace("after BlockPumpkinCarved/a(World, BlockPosition)/use blockposition2", "before BlockPumpkinCarved/a(World, BlockPosition)/call g [2/2]", """
                        // CraftBukkit start
                        if (!world.addEntity(entityirongolem, SpawnReason.BUILD_IRONGOLEM)) {
                            return;
                        }
                        for (BlockPosition pos : blockList.getBlocks()) {
                            world.triggerEffect(2001, pos, Block.getCombinedId(world.getType(pos)));
                        }
                        blockList.updateList();
                        // CraftBukkit end
        """);
    }
}
