package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BiomeBigHills implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BiomeBigHills/a(World, Random, BlockPosition)/block [2/4]", """
                // Paper start - Disable extreme hills emeralds
                if (!world.paperConfig.disableExtremeHillsEmeralds) {

        """);
        source.insert("before BiomeBigHills/a(World, Random, BlockPosition)/block [4/4]", """
                }
                // Paper end block

                // Paper start - Disable extreme hills monster eggs
                if (!world.paperConfig.disableExtremeHillsMonsterEggs) {

        """);
        source.insert("after BiomeBigHills/a(World, Random, BlockPosition)/block [4/4]", """

                }
                // Paper end block
        """);
    }
}
