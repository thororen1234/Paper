package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.structures;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IglooPieces implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before IglooPieces/IglooPiece/handleDataMarker(String, BlockPos, ServerLevelAccessor, RandomSource, BoundingBox)/call below", "after IglooPieces/IglooPiece/handleDataMarker(String, BlockPos, ServerLevelAccessor, RandomSource, BoundingBox)/if [2/2]", """
                        // CraftBukkit start - ensure block transformation
                        // BlockEntity blockEntity = level.getBlockEntity(pos.below());
                        // if (blockEntity instanceof ChestBlockEntity) {
                        //     ((ChestBlockEntity)blockEntity).setLootTable(BuiltInLootTables.IGLOO_CHEST, random.nextLong());
                        // }
                        this.setCraftLootTable(level, pos.below(), random, BuiltInLootTables.IGLOO_CHEST);
                        // CraftBukkit end
        """);
    }
}
