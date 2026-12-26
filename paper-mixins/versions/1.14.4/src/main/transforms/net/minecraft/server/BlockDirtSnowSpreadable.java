package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockDirtSnowSpreadable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockDirtSnowSpreadable/tick(IBlockData, World, BlockPosition, Random)/world", """
                if (this instanceof BlockGrass && world.paperConfig.grassUpdateRate != 1 && (world.paperConfig.grassUpdateRate < 1 || (MinecraftServer.currentTick + blockposition.hashCode()) % world.paperConfig.grassUpdateRate != 0)) { return; } // Paper
        """);
        source.insert("after BlockDirtSnowSpreadable/tick(IBlockData, World, BlockPosition, Random)/use b", """
                        // CraftBukkit start
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(world, blockposition, Blocks.DIRT.getBlockData()).isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("after BlockDirtSnowSpreadable/tick(IBlockData, World, BlockPosition, Random)/call c", "after BlockDirtSnowSpreadable/tick(IBlockData, World, BlockPosition, Random)/call set", """
                                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(world, blockposition, blockposition1, (IBlockData) iblockdata1.set(BlockDirtSnowSpreadable.a, world.getType(blockposition1.up()).getBlock() == Blocks.SNOW)); // CraftBukkit
        """);
    }
}
