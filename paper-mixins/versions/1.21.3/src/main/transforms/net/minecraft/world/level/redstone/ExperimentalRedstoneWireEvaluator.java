package io.papermc.paper.transforms.net.minecraft.world.level.redstone;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ExperimentalRedstoneWireEvaluator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ExperimentalRedstoneWireEvaluator/updatePowerStrength(Level, BlockPos, BlockState, Orientation, boolean)/oldPower", """
                    int oldPower = iblockdata1.getValue(RedStoneWireBlock.POWER); // Paper - Call BlockRedstoneEvent properly; get the previous power from the right state
        """);
    }
}
