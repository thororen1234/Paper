package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockVine implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access VoxelShapes", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.replace("after BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/random", "after BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/call nextInt", """
                if (worldserver.random.nextInt(Math.max(1, (int) (100.0F / worldserver.spigotConfig.vineModifier) * 4)) == 0) { // Spigot
        """);
        source.insert("before BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/if [5/19]", """
                                // CraftBukkit start - Call BlockSpreadEvent
                                BlockPosition source = blockposition;

        """);
        source.replace("head BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/block [6/23]", "before BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/if [6/19]", """
                                    CraftEventFactory.handleBlockSpreadEvent(worldserver, source, blockposition2, (IBlockData) this.getBlockData().set(getDirection(enumdirection1), true), 2);
        """);
        source.replace("head BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/block [7/23]", "tail BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/block [7/23]", """
                                    CraftEventFactory.handleBlockSpreadEvent(worldserver, source, blockposition2, (IBlockData) this.getBlockData().set(getDirection(enumdirection2), true), 2);
        """);
        source.replace("head BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/block [9/23]", "before BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/if [8/19]", """
                                        CraftEventFactory.handleBlockSpreadEvent(worldserver, source, blockposition3, (IBlockData) this.getBlockData().set(getDirection(enumdirection3), true), 2);
        """);
        source.replace("after BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/block [9/23]", "before BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/call nextFloat", """
                                        CraftEventFactory.handleBlockSpreadEvent(worldserver, source, blockposition4, (IBlockData) this.getBlockData().set(getDirection(enumdirection3), true), 2);
        """);
        source.replace("after BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/call nextFloat", "tail BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/block [11/23]", """
                                        CraftEventFactory.handleBlockSpreadEvent(worldserver, source, blockposition2, (IBlockData) this.getBlockData().set(BlockVine.UP, true), 2);
        """);
        source.insert("after BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/if [6/16]", """
                                    // CraftBukkit end
        """);
        source.replace("head BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/block [20/23]", "tail BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/block [20/23]", """
                                    CraftEventFactory.handleBlockSpreadEvent(worldserver, blockposition, blockposition1, iblockdata2, 2); // CraftBukkit
        """);
        source.replace("after BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/not_equal_to", "tail BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/block [23/23]", """
                                    CraftEventFactory.handleBlockSpreadEvent(worldserver, blockposition, blockposition2, iblockdata4, 2); // CraftBukkit
        """);
    }
}
