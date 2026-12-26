package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockScaffolding implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockScaffolding/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/if [1/3]", "before BlockScaffolding/tickAlways(IBlockData, WorldServer, BlockPosition, Random)/if [2/3]", """
                if ((Integer) iblockdata1.get(BlockScaffolding.a) == 7 && !org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(worldserver, blockposition, Blocks.AIR.getBlockData()).isCancelled()) { // CraftBukkit - BlockFadeEvent
        """);
    }
}
