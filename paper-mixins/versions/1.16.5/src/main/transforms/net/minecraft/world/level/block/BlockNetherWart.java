package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockNetherWart implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockNetherWart/tick(IBlockData, WorldServer, BlockPosition, Random)/if", "before BlockNetherWart/tick(IBlockData, WorldServer, BlockPosition, Random)/plus", """
                if (i < 3 && random.nextInt(Math.max(1, (int) (100.0F / worldserver.spigotConfig.wartModifier) * 10)) == 0) { // Spigot
        """);
        source.replace("after BlockNetherWart/tick(IBlockData, WorldServer, BlockPosition, Random)/plus", "after BlockNetherWart/tick(IBlockData, WorldServer, BlockPosition, Random)/call setTypeAndData", """
                    org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(worldserver, blockposition, iblockdata, 2); // CraftBukkit
        """);
    }
}
