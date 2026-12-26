package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldGenVillage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WorldGenVillage/a(ChunkGenerator<?>, Random, int, int, int, int)/type_cast", """
                ((SeededRandom) random).a(chunkgenerator.getSeed(), k2, l2, chunkgenerator.getWorld().spigotConfig.villageSeed); // Spigot
        """);
    }
}
