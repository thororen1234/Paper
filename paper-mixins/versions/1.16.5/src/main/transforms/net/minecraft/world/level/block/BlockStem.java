package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockStem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access VoxelShapeCollision", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.replace("before BlockStem/tick(IBlockData, WorldServer, BlockPosition, Random)/divide", "before BlockStem/tick(IBlockData, WorldServer, BlockPosition, Random)/i", """
                    if (random.nextInt((int) ((100.0F / (this == Blocks.PUMPKIN_STEM ? worldserver.spigotConfig.pumpkinModifier : worldserver.spigotConfig.melonModifier)) * (25.0F / f)) + 1) == 0) { // Spigot
        """);
        source.replace("after BlockStem/tick(IBlockData, WorldServer, BlockPosition, Random)/assignment", "after BlockStem/tick(IBlockData, WorldServer, BlockPosition, Random)/call setTypeAndData", """
                            CraftEventFactory.handleBlockGrowEvent(worldserver, blockposition, iblockdata, 2); // CraftBukkit
        """);
        source.replace("after BlockStem/tick(IBlockData, WorldServer, BlockPosition, Random)/call isAir", "before BlockStem/tick(IBlockData, WorldServer, BlockPosition, Random)/call d", """
                                // CraftBukkit start
                                if (!CraftEventFactory.handleBlockGrowEvent(worldserver, blockposition1, this.blockFruit.getBlockData())) {
                                    return;
                                }
                                // CraftBukkit end
        """);
        source.replace("before BlockStem/a(WorldServer, Random, BlockPosition, IBlockData)/call setTypeAndData", "before BlockStem/a(WorldServer, Random, BlockPosition, IBlockData)/if", """
                CraftEventFactory.handleBlockGrowEvent(worldserver, blockposition, iblockdata1, 2); // CraftBukkit
        """);
    }
}
