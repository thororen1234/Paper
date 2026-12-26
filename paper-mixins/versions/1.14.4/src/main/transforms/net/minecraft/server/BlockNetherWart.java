package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockNetherWart implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockNetherWart/tick(IBlockData, World, BlockPosition, Random)/if", "before BlockNetherWart/tick(IBlockData, World, BlockPosition, Random)/plus", """
                if (i < 3 && random.nextInt(Math.max(1, (int) (100.0F / world.spigotConfig.wartModifier) * 10)) == 0) { // Spigot
        """);
        source.replace("after BlockNetherWart/tick(IBlockData, World, BlockPosition, Random)/plus", "after BlockNetherWart/tick(IBlockData, World, BlockPosition, Random)/call setTypeAndData", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(world, blockposition, iblockdata, 2); // CraftBukkit
        """);
    }
}
