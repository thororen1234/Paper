package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LightningRodBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head LightningRodBlock/onLightningStrike(BlockState, Level, BlockPos)", """
                // CraftBukkit start
                boolean powered = state.getValue(LightningRodBlock.POWERED);
                int old = (powered) ? 15 : 0;
                int current = (!powered) ? 15 : 0;

                org.bukkit.event.block.BlockRedstoneEvent eventRedstone = new org.bukkit.event.block.BlockRedstoneEvent(org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), old, current);
                level.getCraftServer().getPluginManager().callEvent(eventRedstone);

                if (eventRedstone.getNewCurrent() <= 0) {
                    return;
                }
                // CraftBukkit end
        """);
    }
}
