package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockGrowingTop implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BlockGrowingTop/tick(IBlockData, WorldServer, BlockPosition, Random)/random", "after BlockGrowingTop/tick(IBlockData, WorldServer, BlockPosition, Random)/call get", """
                if ((Integer) iblockdata.get(BlockGrowingTop.d) < 25 && random.nextDouble() < (100.0D / worldserver.spigotConfig.kelpModifier) * this.e) { // Spigot
        """);
        source.replace("after BlockGrowingTop/tick(IBlockData, WorldServer, BlockPosition, Random)/call h", "after BlockGrowingTop/tick(IBlockData, WorldServer, BlockPosition, Random)/call a", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(worldserver, blockposition, blockposition1, (IBlockData) iblockdata.a((IBlockState) BlockGrowingTop.d)); // CraftBukkit
        """);
    }
}
