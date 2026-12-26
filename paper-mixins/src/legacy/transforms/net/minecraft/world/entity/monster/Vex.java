package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Vex implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Vex/VexRandomMoveGoal/tick()/call level", """
                        // Paper start - Don't load chunks
                        final net.minecraft.world.level.block.state.BlockState blockState = Vex.this.level().getBlockStateIfLoaded(blockposition1);
                        if (blockState != null && blockState.isAir()) {
                            // Paper end - Don't load chunks
        """);
    }
}
