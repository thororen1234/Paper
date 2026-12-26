package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MushroomBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("MushroomBlock/growMushroom(ServerLevel, BlockPos, BlockState, RandomSource)/equal_to", """
                    SaplingBlock.treeType = (this == Blocks.BROWN_MUSHROOM) ? TreeType.BROWN_MUSHROOM : TreeType.RED_MUSHROOM; // CraftBukkit // Paper
        """);
    }
}
