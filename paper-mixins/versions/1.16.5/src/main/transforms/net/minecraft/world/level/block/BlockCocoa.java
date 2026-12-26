package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCocoa implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockCocoa", """
        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit

        """);
        source.replace("after BlockCocoa/tick(IBlockData, WorldServer, BlockPosition, Random)/random", "before BlockCocoa/tick(IBlockData, WorldServer, BlockPosition, Random)/i", """
                if (worldserver.random.nextInt(Math.max(1, (int) (100.0F / worldserver.spigotConfig.cocoaModifier) * 5)) == 0) { // Spigot
        """);
        source.replace("BlockCocoa/tick(IBlockData, WorldServer, BlockPosition, Random)/plus", """
                        CraftEventFactory.handleBlockGrowEvent(worldserver, blockposition, (IBlockData) iblockdata.set(BlockCocoa.AGE, i + 1), 2); // CraftBukkkit
        """);
        source.replace("head BlockCocoa/a(WorldServer, Random, BlockPosition, IBlockData)/block", "tail BlockCocoa/a(WorldServer, Random, BlockPosition, IBlockData)", """
                CraftEventFactory.handleBlockGrowEvent(worldserver, blockposition, (IBlockData) iblockdata.set(BlockCocoa.AGE, (Integer) iblockdata.get(BlockCocoa.AGE) + 1), 2); // CraftBukkit
        """);
    }
}
