package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderChestBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EnderChestBlockEntity/anonymous/onOpen(Level, BlockPos, BlockState)", """
                // Paper start - delay close callbacks
                @Override
                public boolean delayCallbacks() {
                    return true;
                }
                // Paper end - delay close callbacks

        """);
    }
}
