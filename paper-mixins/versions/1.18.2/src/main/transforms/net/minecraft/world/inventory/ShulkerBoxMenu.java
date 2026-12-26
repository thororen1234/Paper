package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShulkerBoxMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head ShulkerBoxMenu/stillValid(Player)/block", """
                if (!this.checkReachable) return true; // Paper - Add reachable override for ContainerShulkerBox
        """);
    }
}
