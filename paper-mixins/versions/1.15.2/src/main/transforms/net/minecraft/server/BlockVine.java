package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockVine implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.replace("BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/call nextInt", """
                } else if (worldserver.random.nextInt(Math.max(1, (int) (100.0F / worldserver.spigotConfig.vineModifier) * 4)) == 0) { // Spigot
        """);
        source.insert("before BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/if [7/21]", """
                                // CraftBukkit start - Call BlockSpreadEvent
                                BlockPosition source = blockposition;

        """);
        source.replace("head BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/block [9/26]", "before BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/if [8/21]", """
                                    CraftEventFactory.handleBlockSpreadEvent(worldserver, source, blockposition2, (IBlockData) this.getBlockData().set(getDirection(enumdirection1), true), 2);
        """);
        source.replace("after BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/block [9/26]", "tail BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/block [10/26]", """
                                    CraftEventFactory.handleBlockSpreadEvent(worldserver, source, blockposition2, (IBlockData) this.getBlockData().set(getDirection(enumdirection2), true), 2);
        """);
        source.replace("head BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/block [12/26]", "before BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/if [10/21]", """
                                        CraftEventFactory.handleBlockSpreadEvent(worldserver, source, blockposition3, (IBlockData) this.getBlockData().set(getDirection(enumdirection3), true), 2);
        """);
        source.replace("head BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/block [13/26]", "before BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/call nextFloat", """
                                        CraftEventFactory.handleBlockSpreadEvent(worldserver, source, blockposition4, (IBlockData) this.getBlockData().set(getDirection(enumdirection3), true), 2);
        """);
        source.replace("after BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/call nextFloat", "tail BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/block [14/26]", """
                                        CraftEventFactory.handleBlockSpreadEvent(worldserver, source, blockposition2, (IBlockData) this.getBlockData().set(BlockVine.UP, true), 2);
        """);
        source.insert("after BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/if [8/18]", """
                                    // CraftBukkit end
        """);
        source.replace("head BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/block [23/26]", "tail BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/block [23/26]", """
                                    CraftEventFactory.handleBlockSpreadEvent(worldserver, blockposition, blockposition1, iblockdata3, 2); // CraftBukkit
        """);
        source.replace("head BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/block [26/26]", "tail BlockVine/tick(IBlockData, WorldServer, BlockPosition, Random)/block [26/26]", """
                                    CraftEventFactory.handleBlockSpreadEvent(worldserver, blockposition, blockposition2, iblockdata5, 2); // CraftBukkit
        """);
    }
}
