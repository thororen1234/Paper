package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySquid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntitySquid/V()", """
            /* CraftBukkit start - Delegate to Entity to use existing inWater value
        """);
        source.insert("after EntitySquid/V()", """
            // CraftBukkit end */
        """);
        source.replace("head EntitySquid/bR()", "tail EntitySquid/bR()", """
                // PaperSpigot - Configurable squid spawn range
                return this.locY > this.world.paperSpigotConfig.squidMinSpawnHeight && this.locY < (double) this.world.paperSpigotConfig.squidMaxSpawnHeight && super.bR();
        """);
    }
}
