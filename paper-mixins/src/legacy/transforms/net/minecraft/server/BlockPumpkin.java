package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPumpkin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.util.BlockStateListPopulator;
        import org.bukkit.event.block.BlockRedstoneEvent;
        import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
        // CraftBukkit end
        """);
        source.insert("before BlockPumpkin/c(World, BlockPosition)/if [1/2]", """
                BlockStateListPopulator blockList = new BlockStateListPopulator(world.getWorld()); // CraftBukkit - Use BlockStateListPopulator
        """);
        source.replace("BlockPumpkin/c(World, BlockPosition)/use shapedetectorblock", """
                        // CraftBukkit start
                        // world.setTypeAndData(shapedetectorblock.d(), Blocks.AIR.getBlockData(), 2);
                        BlockPosition pos = shapedetectorblock.getPosition();
                        blockList.setTypeId(pos.getX(), pos.getY(), pos.getZ(), 0);
                        // CraftBukkit end
        """);
        source.replace(
            //? if >= 1.12.2 {
            "after BlockPumpkin/c(World, BlockPosition)/plus [1/4]", "before BlockPumpkin/c(World, BlockPosition)/call g [1/2]",
            //?} else {
            /*"after BlockPumpkin/c(World, BlockPosition)/plus [1/4]", "after BlockPumpkin/c(World, BlockPosition)/call addEntity [1/2]",
            *///?}
            """
                    // CraftBukkit start
                    if (world.addEntity(entitysnowman, SpawnReason.BUILD_SNOWMAN)) {
                        blockList.updateList();
        """);
        source.insert(
            //? if >= 1.12.2 {
            "tail BlockPumpkin/c(World, BlockPosition)/block [2/14]",
            //?} else {
            /*"tail BlockPumpkin/c(World, BlockPosition)/block [2/12]",
            *///?}
            """
                    } // CraftBukkit end
        """);
        source.replace(
            //? if >= 1.12.2 {
            "after BlockPumpkin/c(World, BlockPosition)/k", "tail BlockPumpkin/c(World, BlockPosition)/block [10/14]",
            //?} else {
            /*"after BlockPumpkin/c(World, BlockPosition)/k", "tail BlockPumpkin/c(World, BlockPosition)/block [9/12]",
            *///?}
            """
                                // CraftBukkit start
                                // world.setTypeAndData(shapedetector_shapedetectorcollection.a(i, k, 0).getPosition(), Blocks.AIR.getBlockData(), 2);
                                BlockPosition pos = shapedetector_shapedetectorcollection.a(i, k, 0).getPosition();
                                blockList.setTypeId(pos.getX(), pos.getY(), pos.getZ(), 0);
                                // CraftBukkit end
        """);
        source.replace(
            //? if >= 1.12.2 {
            "after BlockPumpkin/c(World, BlockPosition)/plus [3/4]", "before BlockPumpkin/c(World, BlockPosition)/call g [2/2]",
            //?} else {
            /*"after BlockPumpkin/c(World, BlockPosition)/plus [3/4]", "after BlockPumpkin/c(World, BlockPosition)/call addEntity [2/2]",
            *///?}
            """
                    // CraftBukkit start
                    if (world.addEntity(entityirongolem, SpawnReason.BUILD_IRONGOLEM)) {
                        blockList.updateList();
        """);
        source.insert("after BlockPumpkin/c(World, BlockPosition)/if [2/2]", """
                    } // CraftBukkit end
        """);
    }
}
