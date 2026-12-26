package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecartHopper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after MinecartHopper/setEnabled(boolean)", """

            // Paper start - add back getLevel
            @Override
            public net.minecraft.world.level.Level getLevel() {
                return this.level;
            }
            // Paper end
        """);
    }
}
