package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySquid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EntitySquid/<init>(World)/type_cast", "before EntitySquid/<init>(World)/divide", """
                //this.random.setSeed((long) (1 + this.getId())); // Paper
        """);
        source.replace("head EntitySquid/P()", "tail EntitySquid/P()", """
                // Paper - Make max spawn height configurable
                final double maxHeight = world.paperConfig.squidMaxSpawnHeight > 0 ? world.paperConfig.squidMaxSpawnHeight : world.getSeaLevel();
                return this.locY > this.world.spigotConfig.squidSpawnRangeMin && this.locY < maxHeight && super.P(); // Spigot
        """);
    }
}
