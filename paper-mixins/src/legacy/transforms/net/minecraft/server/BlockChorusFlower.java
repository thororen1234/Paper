package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockChorusFlower implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.replace("after BlockChorusFlower/b(World, BlockPosition, IBlockData, Random)/null_literal", "before BlockChorusFlower/b(World, BlockPosition, IBlockData, Random)/if [12/16]", """
                                // world.setTypeAndData(blockposition, Blocks.CHORUS_PLANT.getBlockData(), 2);
                                // this.a(world, blockposition1, i);
                                // CraftBukkit start - add event
                                BlockPosition target = blockposition1;
                                if (CraftEventFactory.handleBlockSpreadEvent(
                                        world.getWorld().getBlockAt(target.getX(), target.getY(), target.getZ()),
                                        world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()),
                                        this,
                                        toLegacyData(this.getBlockData().set(BlockChorusFlower.AGE, Integer.valueOf(i)))
                                )) {
                                    world.setTypeAndData(blockposition, Blocks.CHORUS_PLANT.getBlockData(), 2);
                                    world.triggerEffect(1033, blockposition, 0);
                                }
                                // CraftBukkit end
        """);
        source.replace("after BlockChorusFlower/b(World, BlockPosition, IBlockData, Random)/call opposite", "tail BlockChorusFlower/b(World, BlockPosition, IBlockData, Random)/block [18/21]", """
                                        // CraftBukkit start - add event
                                        // this.a(world, blockposition2, i + 1);
                                        BlockPosition target = blockposition2;
                                        if (CraftEventFactory.handleBlockSpreadEvent(
                                                world.getWorld().getBlockAt(target.getX(), target.getY(), target.getZ()),
                                                world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()),
                                                this,
                                                toLegacyData(this.getBlockData().set(BlockChorusFlower.AGE, Integer.valueOf(i + 1)))
                                        )) {
                                            world.triggerEffect(1033, blockposition, 0);
                                            flag2 = true;
                                        }
                                        // CraftBukkit end
        """);
        source.replace("head BlockChorusFlower/b(World, BlockPosition, IBlockData, Random)/block [20/21]", "tail BlockChorusFlower/b(World, BlockPosition, IBlockData, Random)/block [20/21]", """
                                    // CraftBukkit - add event
                                    if (CraftEventFactory.handleBlockGrowEvent(
                                            world,
                                            blockposition.getX(),
                                            blockposition.getY(),
                                            blockposition.getZ(),
                                            this,
                                            toLegacyData(iblockdata.set(BlockChorusFlower.AGE, Integer.valueOf(5)))
                                    )) {
                                        world.triggerEffect(1034, blockposition, 0);
                                    }
                                    // this.c(world, blockposition);
                                    // CraftBukkit end
        """);
        source.replace("head BlockChorusFlower/b(World, BlockPosition, IBlockData, Random)/block [21/21]", "tail BlockChorusFlower/b(World, BlockPosition, IBlockData, Random)/block [21/21]", """
                                // CraftBukkit - add event
                                if (CraftEventFactory.handleBlockGrowEvent(
                                        world,
                                        blockposition.getX(),
                                        blockposition.getY(),
                                        blockposition.getZ(),
                                        this,
                                        toLegacyData(iblockdata.set(BlockChorusFlower.AGE, Integer.valueOf(5)))
                                )) {
                                    world.triggerEffect(1034, blockposition, 0);
                                }
                                // this.c(world, blockposition);
                                // CraftBukkit end
        """);
    }
}
