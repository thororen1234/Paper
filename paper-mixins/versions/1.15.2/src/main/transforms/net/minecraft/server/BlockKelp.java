package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockKelp implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockKelp/tick(IBlockData, WorldServer, BlockPosition, Random)/equal_to", "after BlockKelp/tick(IBlockData, WorldServer, BlockPosition, Random)/call a", """
                    if (iblockdata1.getBlock() == Blocks.WATER && (Integer) iblockdata.get(BlockKelp.a) < 25 && random.nextDouble() < (100.0D / worldserver.spigotConfig.kelpModifier) * 0.14D) { // Spigot
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(worldserver, blockposition, blockposition1, (IBlockData) iblockdata.a((IBlockState) BlockKelp.a)); // CraftBukkit
        """);
    }
}
