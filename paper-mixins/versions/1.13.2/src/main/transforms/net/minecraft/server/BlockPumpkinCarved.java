package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPumpkinCarved implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access function", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.util.BlockStateListPopulator;
        import org.bukkit.event.block.BlockRedstoneEvent;
        import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
        // CraftBukkit end
        """);
        source.insert("before BlockPumpkinCarved/a(World, BlockPosition)/if [1/2]", """
                BlockStateListPopulator blockList = new BlockStateListPopulator(world); // CraftBukkit - Use BlockStateListPopulator
        """);
        source.replace("BlockPumpkinCarved/a(World, BlockPosition)/use shapedetectorblock1", """
                        blockList.setTypeAndData(shapedetectorblock1.getPosition(), Blocks.AIR.getBlockData(), 2); // CraftBukkit
        """);
        source.replace("BlockPumpkinCarved/a(World, BlockPosition)/entitysnowman", """
                    EntitySnowman entitysnowman = EntityTypes.SNOW_GOLEM.create(world); // Paper
        """);
        source.replace("after BlockPumpkinCarved/a(World, BlockPosition)/plus [1/3]", "before BlockPumpkinCarved/a(World, BlockPosition)/call g [1/7]", """
                    // CraftBukkit start
                    if (!world.addEntity(entitysnowman, SpawnReason.BUILD_SNOWMAN)) {
                        return;
                    }
                    blockList.updateList();
                    // CraftBukkit end
        """);
        source.replace("after BlockPumpkinCarved/a(World, BlockPosition)/l", "tail BlockPumpkinCarved/a(World, BlockPosition)/block [9/13]", """
                                blockList.setTypeAndData(shapedetector_shapedetectorcollection.a(i, l, 0).getPosition(), Blocks.AIR.getBlockData(), 2); // CraftBukkit
        """);
        source.replace("after BlockPumpkinCarved/a(World, BlockPosition)/blockposition2", "after BlockPumpkinCarved/a(World, BlockPosition)/entityirongolem", """
                        EntityIronGolem entityirongolem = EntityTypes.IRON_GOLEM.create(world); // Paper
        """);
        source.replace("after BlockPumpkinCarved/a(World, BlockPosition)/plus [2/3]", "before BlockPumpkinCarved/a(World, BlockPosition)/call g [5/7]", """
                        // CraftBukkit start
                        if (!world.addEntity(entityirongolem, SpawnReason.BUILD_IRONGOLEM)) {
                            return;
                        }
                        blockList.updateList();
                        // CraftBukkit end
        """);
    }
}
