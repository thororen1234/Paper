package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockDirtSnowSpreadable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access server", """
        import net.minecraft.server.MinecraftServer;
        """);
        source.insert("after BlockDirtSnowSpreadable/tick(IBlockData, WorldServer, BlockPosition, Random)/random", """
                if (this instanceof BlockGrass && worldserver.paperConfig.grassUpdateRate != 1 && (worldserver.paperConfig.grassUpdateRate < 1 || (MinecraftServer.currentTick + blockposition.hashCode()) % worldserver.paperConfig.grassUpdateRate != 0)) { return; } // Paper
        """);
        source.insert("after BlockDirtSnowSpreadable/tick(IBlockData, WorldServer, BlockPosition, Random)/logical_complement", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(worldserver, blockposition, Blocks.DIRT.getBlockData()).isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("after BlockDirtSnowSpreadable/tick(IBlockData, WorldServer, BlockPosition, Random)/call c", "after BlockDirtSnowSpreadable/tick(IBlockData, WorldServer, BlockPosition, Random)/call set", """
                                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(worldserver, blockposition, blockposition1, (IBlockData) iblockdata1.set(BlockDirtSnowSpreadable.a, worldserver.getType(blockposition1.up()).a(Blocks.SNOW))); // CraftBukkit
        """);
    }
}
