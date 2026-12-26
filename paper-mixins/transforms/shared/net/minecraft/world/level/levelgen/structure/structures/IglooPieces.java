package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.structures;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IglooPieces implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("IglooPieces/IglooPiece/handleDataMarker(String, BlockPos, ServerLevelAccessor, RandomSource, BoundingBox)/if [2/2]", """
                        // CraftBukkit start - ensure block transformation
                        // if (level.getBlockEntity(position.below()) instanceof ChestBlockEntity chestBlockEntity) {
                        //     chestBlockEntity.setLootTable(BuiltInLootTables.IGLOO_CHEST, random.nextLong());
                        // }
                        this.setCraftLootTable(level, position.below(), random, BuiltInLootTables.IGLOO_CHEST);
                        // CraftBukkit end
        """);
    }
}
