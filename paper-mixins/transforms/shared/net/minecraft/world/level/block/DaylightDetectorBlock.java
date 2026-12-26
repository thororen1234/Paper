package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DaylightDetectorBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DaylightDetectorBlock/updateSignalStrength(BlockState, Level, BlockPos)/call setValue", """
                    target = org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(level, pos, state.getValue(POWER), target).getNewCurrent(); // Paper - Call BlockRedstoneEvent
        """);
    }
}
