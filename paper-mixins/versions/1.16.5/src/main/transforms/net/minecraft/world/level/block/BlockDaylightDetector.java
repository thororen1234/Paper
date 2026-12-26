package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockDaylightDetector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockDaylightDetector/d(IBlockData, World, BlockPosition)/call set", """
                        i = org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(world, blockposition, ((Integer) iblockdata.get(POWER)), i).getNewCurrent(); // CraftBukkit - Call BlockRedstoneEvent
        """);
    }
}
