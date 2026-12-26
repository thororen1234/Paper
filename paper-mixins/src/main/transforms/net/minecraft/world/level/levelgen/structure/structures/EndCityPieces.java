package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.structures;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EndCityPieces implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EndCityPieces/EndCityPiece/handleDataMarker(String, BlockPos, ServerLevelAccessor, RandomSource, BoundingBox)/call setBlockEntityLootTable", """
                            // CraftBukkit start - ensure block transformation
                            // RandomizableContainer.setBlockEntityLootTable(level, random, chestPosition, BuiltInLootTables.END_CITY_TREASURE);
                            this.setCraftLootTable(level, chestPosition, random, BuiltInLootTables.END_CITY_TREASURE);
                            // CraftBukkit end
        """);
    }
}
