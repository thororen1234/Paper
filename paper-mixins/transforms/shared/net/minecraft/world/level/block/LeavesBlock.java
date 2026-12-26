package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LeavesBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LeavesBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call dropResources", """
                    // CraftBukkit start
                    org.bukkit.event.block.LeavesDecayEvent event = new org.bukkit.event.block.LeavesDecayEvent(org.bukkit.craftbukkit.block.CraftBlock.at(level, pos));
                    level.getCraftServer().getPluginManager().callEvent(event);

                    if (event.isCancelled() || !level.getBlockState(pos).is(this)) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
