package io.papermc.paper.transforms.net.minecraft.world.entity.decoration;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HangingEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after HangingEntity/block", "before HangingEntity/pos", """
            private int checkInterval; { this.checkInterval = this.getId() % this.level.spigotConfig.hangingTickFrequency; } // Paper
        """);
    }
}
