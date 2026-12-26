package io.papermc.paper.transforms.net.minecraft.world.level.redstone;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ExperimentalRedstoneWireEvaluator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ExperimentalRedstoneWireEvaluator/updatePowerStrength(Level, BlockPos, BlockState, Orientation, boolean)/call is", """
                    // Paper start - Call BlockRedstoneEvent
                    if (state.is(this.wireBlock) && !state.getValue(RedstoneWireBlock.POWER).equals(newLevel)) {
                        newLevel = org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(level, pos, state.getValue(RedstoneWireBlock.POWER), newLevel).getNewCurrent();
                    }
                    // Paper end - Call BlockRedstoneEvent
        """);
    }
}
