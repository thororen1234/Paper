package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenVillage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after WorldGenVillage/a(int, int)/j1", "after WorldGenVillage/a(int, int)/random", """
                Random random = this.c.a(i1, j1, this.c.spigotConfig.villageSeed); // Spigot
        """);
    }
}
