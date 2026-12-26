package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PressurePlateBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PressurePlateBlock/getSignalStrength(Level, BlockPos)/entity", """
                        if (entity.isIgnoringBlockTriggers()) continue; // Paper - don't call event for ignored entities
        """);
    }
}
