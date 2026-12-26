package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockChorusFlower implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access phys", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.replace("after BlockChorusFlower/tick(IBlockData, WorldServer, BlockPosition, Random)/null_literal", "before BlockChorusFlower/tick(IBlockData, WorldServer, BlockPosition, Random)/if [10/13]", """
                            // CraftBukkit start - add event
                            if (CraftEventFactory.handleBlockSpreadEvent(worldserver, blockposition, blockposition1, this.getBlockData().set(BlockChorusFlower.AGE, Integer.valueOf(i)), 2)) {
                                worldserver.setTypeAndData(blockposition, this.b.a((IBlockAccess) worldserver, blockposition), 2);
                                this.a(worldserver, blockposition1, i);
                            }
                            // CraftBukkit end
        """);
        source.replace("after BlockChorusFlower/tick(IBlockData, WorldServer, BlockPosition, Random)/call opposite", "tail BlockChorusFlower/tick(IBlockData, WorldServer, BlockPosition, Random)/block [15/18]", """
                                    // CraftBukkit start - add event
                                    if (CraftEventFactory.handleBlockSpreadEvent(worldserver, blockposition, blockposition2, this.getBlockData().set(BlockChorusFlower.AGE, Integer.valueOf(i + 1)), 2)) {
                                        this.a(worldserver, blockposition2, i + 1);
                                        flag2 = true;
                                    }
                                    // CraftBukkit end
        """);
        source.insert("head BlockChorusFlower/tick(IBlockData, WorldServer, BlockPosition, Random)/block [17/18]", """
                                // CraftBukkit - add event
                                if (CraftEventFactory.handleBlockGrowEvent(worldserver, blockposition, this.getBlockData().set(BlockChorusFlower.AGE, Integer.valueOf(5)), 2)) {
                                    this.a((World) worldserver, blockposition);
                                }
                                // CraftBukkit end
                            }
                        } else {
                            // CraftBukkit - add event
                            if (CraftEventFactory.handleBlockGrowEvent(worldserver, blockposition, this.getBlockData().set(BlockChorusFlower.AGE, Integer.valueOf(5)), 2)) {
        """);
        source.replace("after BlockChorusFlower/tick(IBlockData, WorldServer, BlockPosition, Random)/if [11/11]", "tail BlockChorusFlower/tick(IBlockData, WorldServer, BlockPosition, Random)/block [18/18]", """
                            // CraftBukkit end
        """);
    }
}
