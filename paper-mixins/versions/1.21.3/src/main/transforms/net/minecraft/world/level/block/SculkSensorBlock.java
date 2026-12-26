package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SculkSensorBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head SculkSensorBlock/canActivate(BlockState)", "tail SculkSensorBlock/canActivate(BlockState)", """
                return state.getBlock() instanceof SculkSensorBlock && SculkSensorBlock.getPhase(state) == SculkSensorPhase.INACTIVE; // Paper - Check for a valid type
        """);
    }
}
