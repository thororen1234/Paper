package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockDirtSnowSpreadable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head BlockDirtSnowSpreadable/a(IBlockData, World, BlockPosition, Random)", """
                if (this instanceof BlockGrass && world.paperConfig.grassUpdateRate != 1 && (world.paperConfig.grassUpdateRate < 1 || (MinecraftServer.currentTick + blockposition.hashCode()) % world.paperConfig.grassUpdateRate != 0)) { return; } // Paper
        """);
        source.insert("after BlockDirtSnowSpreadable/a(IBlockData, World, BlockPosition, Random)/type_cast", """
                        // CraftBukkit start
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(world, blockposition, Blocks.DIRT.getBlockData()).isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("after BlockDirtSnowSpreadable/a(IBlockData, World, BlockPosition, Random)/call b", "after BlockDirtSnowSpreadable/a(IBlockData, World, BlockPosition, Random)/use this", """
                                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(world, blockposition, blockposition1, this.getBlockData()); // CraftBukkit
        """);
    }
}
