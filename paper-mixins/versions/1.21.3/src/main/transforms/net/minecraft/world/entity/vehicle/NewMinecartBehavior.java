package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NewMinecartBehavior implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head NewMinecartBehavior/getSlowdownFactor()/block", """
                if (this.minecart.frictionState == net.kyori.adventure.util.TriState.FALSE) return 1; // Paper
        """);
    }
}
