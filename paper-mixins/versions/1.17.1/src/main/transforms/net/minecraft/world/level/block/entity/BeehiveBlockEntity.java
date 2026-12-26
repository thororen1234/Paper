package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BeehiveBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BeehiveBlockEntity/getHoneyLevel(BlockState)", """
            // Paper start - Add EntityBlockStorage clearEntities
            public void clearBees() {
                this.stored.clear();
            }
            // Paper end
        """);
    }
}
