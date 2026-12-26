package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.structures;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShipwreckPieces implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ShipwreckPieces/ShipwreckPiece/handleDataMarker(String, BlockPos, ServerLevelAccessor, RandomSource, BoundingBox)/call below", """
                        // CraftBukkit start
                        // RandomizableContainer.setBlockEntityLootTable(level, random, pos.below(), resourceKey);
                        this.setCraftLootTable(level, position.below(), random, lootTable);
                        // CraftBukkit end
        """);
    }
}
