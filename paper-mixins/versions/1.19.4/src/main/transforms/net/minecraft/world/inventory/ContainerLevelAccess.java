package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerLevelAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail ContainerLevelAccess/anonymous", """
                // Paper start
                @Override
                public org.bukkit.Location getLocation() {
                    return null;
                }
                // Paper end
        """);
    }
}
