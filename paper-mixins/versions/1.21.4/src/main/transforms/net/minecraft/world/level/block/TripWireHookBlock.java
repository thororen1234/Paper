package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TripWireHookBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after TripWireHookBlock/calculateState(Level, BlockPos, BlockState, boolean, boolean, int, BlockState)/if [7/12]", """
                    // CraftBukkit start
                    org.bukkit.event.block.BlockRedstoneEvent eventRedstone = new org.bukkit.event.block.BlockRedstoneEvent(org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), 15, 0);
                    level.getCraftServer().getPluginManager().callEvent(eventRedstone);

                    if (eventRedstone.getNewCurrent() > 0) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.insert("head TripWireHookBlock/calculateState(Level, BlockPos, BlockState, boolean, boolean, int, BlockState)/block [11/16]", """
                        if (level.getBlockState(pos).is(Blocks.TRIPWIRE_HOOK)) // Paper - Validate tripwire hook placement before update
        """);
    }
}
