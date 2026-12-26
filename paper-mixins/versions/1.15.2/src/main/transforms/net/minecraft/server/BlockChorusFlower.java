package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockChorusFlower implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.insert("before BlockChorusFlower/tick(IBlockData, WorldServer, BlockPosition, Random)/blockposition1", """
                    if (worldserver.paperConfig.fixZeroTickInstantGrowFarms && !randomTick) return; // Paper - fix MC-113809
        """);
        source.replace("after BlockChorusFlower/tick(IBlockData, WorldServer, BlockPosition, Random)/null_literal", "before BlockChorusFlower/tick(IBlockData, WorldServer, BlockPosition, Random)/if [11/14]", """
                                // CraftBukkit start - add event
                                if (CraftEventFactory.handleBlockSpreadEvent(worldserver, blockposition, blockposition1, this.getBlockData().set(BlockChorusFlower.AGE, Integer.valueOf(i)), 2)) {
                                    worldserver.setTypeAndData(blockposition, this.b.a((IBlockAccess) worldserver, blockposition), 2);
                                    this.b(worldserver, blockposition1, i);
                                }
                                // CraftBukkit end
        """);
        source.replace("after BlockChorusFlower/tick(IBlockData, WorldServer, BlockPosition, Random)/call opposite", "tail BlockChorusFlower/tick(IBlockData, WorldServer, BlockPosition, Random)/block [17/20]", """
                                        // CraftBukkit start - add event
                                        if (CraftEventFactory.handleBlockSpreadEvent(worldserver, blockposition, blockposition2, this.getBlockData().set(BlockChorusFlower.AGE, Integer.valueOf(i + 1)), 2)) {
                                            this.b(worldserver, blockposition2, i + 1);
                                            flag2 = true;
                                        }
                                        // CraftBukkit end
        """);
        source.insert("head BlockChorusFlower/tick(IBlockData, WorldServer, BlockPosition, Random)/block [19/20]", """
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
        source.replace("after BlockChorusFlower/tick(IBlockData, WorldServer, BlockPosition, Random)/if [12/12]", "tail BlockChorusFlower/tick(IBlockData, WorldServer, BlockPosition, Random)/block [20/20]", """
                                // CraftBukkit end
        """);
    }
}
