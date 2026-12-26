package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DaylightDetectorBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DaylightDetectorBlock/updateSignalStrength(BlockState, Level, BlockPos)/use Integer", """
                    i = org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(level, pos, state.getValue(DaylightDetectorBlock.POWER), i).getNewCurrent(); // CraftBukkit - Call BlockRedstoneEvent
        """);
    }
}
