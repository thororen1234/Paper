package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockVine implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.replace("BlockVine/tick(IBlockData, World, BlockPosition, Random)/call nextInt", """
                    } else if (world.random.nextInt(Math.max(1, (int) (100.0F / world.spigotConfig.vineModifier) * 4)) == 0) { // Spigot
        """);
        source.insert("before BlockVine/tick(IBlockData, World, BlockPosition, Random)/if [8/22]", """
                                    // CraftBukkit start - Call BlockSpreadEvent
                                    BlockPosition source = blockposition;

        """);
        source.replace("head BlockVine/tick(IBlockData, World, BlockPosition, Random)/block [10/27]", "before BlockVine/tick(IBlockData, World, BlockPosition, Random)/if [9/22]", """
                                        CraftEventFactory.handleBlockSpreadEvent(world, source, blockposition2, (IBlockData) this.getBlockData().set(getDirection(enumdirection1), true), 2);
        """);
        source.replace("head BlockVine/tick(IBlockData, World, BlockPosition, Random)/block [11/27]", "tail BlockVine/tick(IBlockData, World, BlockPosition, Random)/block [11/27]", """
                                        CraftEventFactory.handleBlockSpreadEvent(world, source, blockposition2, (IBlockData) this.getBlockData().set(getDirection(enumdirection2), true), 2);
        """);
        source.replace("head BlockVine/tick(IBlockData, World, BlockPosition, Random)/block [13/27]", "before BlockVine/tick(IBlockData, World, BlockPosition, Random)/if [11/22]", """
                                            CraftEventFactory.handleBlockSpreadEvent(world, source, blockposition3, (IBlockData) this.getBlockData().set(getDirection(enumdirection3), true), 2);
        """);
        source.replace("head BlockVine/tick(IBlockData, World, BlockPosition, Random)/block [14/27]", "before BlockVine/tick(IBlockData, World, BlockPosition, Random)/call nextFloat", """
                                            CraftEventFactory.handleBlockSpreadEvent(world, source, blockposition4, (IBlockData) this.getBlockData().set(getDirection(enumdirection3), true), 2);
        """);
        source.replace("after BlockVine/tick(IBlockData, World, BlockPosition, Random)/call nextFloat", "tail BlockVine/tick(IBlockData, World, BlockPosition, Random)/block [15/27]", """
                                            CraftEventFactory.handleBlockSpreadEvent(world, source, blockposition2, (IBlockData) this.getBlockData().set(BlockVine.UP, true), 2);
        """);
        source.insert("after BlockVine/tick(IBlockData, World, BlockPosition, Random)/if [9/19]", """
                                        // CraftBukkit end
        """);
        source.replace("head BlockVine/tick(IBlockData, World, BlockPosition, Random)/block [24/27]", "tail BlockVine/tick(IBlockData, World, BlockPosition, Random)/block [24/27]", """
                                        CraftEventFactory.handleBlockSpreadEvent(world, blockposition, blockposition1, iblockdata3, 2); // CraftBukkit
        """);
        source.replace("head BlockVine/tick(IBlockData, World, BlockPosition, Random)/block [27/27]", "tail BlockVine/tick(IBlockData, World, BlockPosition, Random)/block [27/27]", """
                                        CraftEventFactory.handleBlockSpreadEvent(world, blockposition, blockposition2, iblockdata5, 2); // CraftBukkit
        """);
    }
}
