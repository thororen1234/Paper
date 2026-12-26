package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Hopper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail Hopper/getLevelX()", """
            net.minecraft.world.level.Level getLevel(); // Paper

            default net.minecraft.core.BlockPos getBlockPosition() { return new net.minecraft.core.BlockPos(getLevelX(), getLevelY(), getLevelZ()); } // Paper

        """);
    }
}
