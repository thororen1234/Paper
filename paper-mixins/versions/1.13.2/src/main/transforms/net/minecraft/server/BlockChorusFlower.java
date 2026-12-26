package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockChorusFlower implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.replace("after BlockChorusFlower/a(IBlockData, World, BlockPosition, Random)/null_literal", "before BlockChorusFlower/a(IBlockData, World, BlockPosition, Random)/if [11/14]", """
                                // CraftBukkit start - add event
                                if (CraftEventFactory.handleBlockSpreadEvent(world, blockposition, blockposition1, this.getBlockData().set(BlockChorusFlower.AGE, Integer.valueOf(i)), 2)) {
                                    world.setTypeAndData(blockposition, this.b.a((IBlockAccess) world, blockposition), 2);
                                    this.b(world, blockposition1, i);
                                }
                                // CraftBukkit end
        """);
        source.replace("after BlockChorusFlower/a(IBlockData, World, BlockPosition, Random)/call opposite", "tail BlockChorusFlower/a(IBlockData, World, BlockPosition, Random)/block [17/20]", """
                                        // CraftBukkit start - add event
                                        if (CraftEventFactory.handleBlockSpreadEvent(world, blockposition, blockposition2, this.getBlockData().set(BlockChorusFlower.AGE, Integer.valueOf(i + 1)), 2)) {
                                            this.b(world, blockposition2, i + 1);
                                            flag2 = true;
                                        }
                                        // CraftBukkit end
        """);
        source.insert("head BlockChorusFlower/a(IBlockData, World, BlockPosition, Random)/block [19/20]", """
                                    // CraftBukkit - add event
                                    if (CraftEventFactory.handleBlockGrowEvent(world, blockposition, this.getBlockData().set(BlockChorusFlower.AGE, Integer.valueOf(5)), 2)) {
                                        this.a(world, blockposition);
                                    }
                                    // CraftBukkit end
                                }
                            } else {
                                // CraftBukkit - add event
                                if (CraftEventFactory.handleBlockGrowEvent(world, blockposition, this.getBlockData().set(BlockChorusFlower.AGE, Integer.valueOf(5)), 2)) {
        """);
        source.replace("after BlockChorusFlower/a(IBlockData, World, BlockPosition, Random)/if [12/12]", "tail BlockChorusFlower/a(IBlockData, World, BlockPosition, Random)/block [20/20]", """
                                // CraftBukkit end
        """);
    }
}
