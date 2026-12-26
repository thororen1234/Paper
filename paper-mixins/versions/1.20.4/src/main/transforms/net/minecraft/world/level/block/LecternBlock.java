package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LecternBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head LecternBlock/changePowered(Level, BlockPos, BlockState, boolean)", """
                // Paper start - call BlockRedstoneEvents for lecterns
                final int currentRedstoneLevel = state.getValue(LecternBlock.POWERED) ? 15 : 0, targetRedstoneLevel = powered ? 15 : 0;
                if (currentRedstoneLevel != targetRedstoneLevel) {
                    final org.bukkit.event.block.BlockRedstoneEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(world, pos, currentRedstoneLevel, targetRedstoneLevel);

                    if (event.getNewCurrent() != targetRedstoneLevel) {
                        return;
                    }
                }
                // Paper end - call BlockRedstoneEvents for lecterns
        """);
    }
}
