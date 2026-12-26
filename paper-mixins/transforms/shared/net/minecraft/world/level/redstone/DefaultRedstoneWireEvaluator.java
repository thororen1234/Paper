package io.papermc.paper.transforms.net.minecraft.world.level.redstone;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DefaultRedstoneWireEvaluator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DefaultRedstoneWireEvaluator/updatePowerStrength(Level, BlockPos, BlockState, Orientation, boolean)/call getValue", """
                // Paper start - Call BlockRedstoneEvent
                int previousStrength = state.getValue(RedstoneWireBlock.POWER);
                if (previousStrength != targetStrength && level.getBlockState(pos) == state) {
                    targetStrength = org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(level, pos, previousStrength, targetStrength).getNewCurrent();
                }
                if (previousStrength != targetStrength) {
                    // Paper end - Call BlockRedstoneEvent
        """);
        source.replace("DefaultRedstoneWireEvaluator/calculateTargetStrength(Level, BlockPos)/pos", """
            public int calculateTargetStrength(final Level level, final BlockPos pos) { // Paper - Optimize redstone
        """);
    }
}
