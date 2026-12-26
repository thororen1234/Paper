package io.papermc.paper.transforms.net.minecraft.world.level.redstone;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ExperimentalRedstoneUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ExperimentalRedstoneUtils/initialOrientation(Level, Direction, Direction)/if [3/3]", """
                    // Paper start - Optimize redstone (Alternate Current) - use default front instead of random
                    else if (level.paperConfig().misc.redstoneImplementation == io.papermc.paper.configuration.WorldConfiguration.Misc.RedstoneImplementation.ALTERNATE_CURRENT) {
                        orientation = orientation.withFront(Direction.WEST);
                    }
                    // Paper end - Optimize redstone (Alternate Current)
        """);
    }
}
