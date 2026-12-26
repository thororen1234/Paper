package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.structures;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class OceanRuinPieces implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head OceanRuinPieces/OceanRuinPiece/handleDataMarker(String, BlockPos, ServerLevelAccessor, RandomSource, BoundingBox)/block [2/7]", "after OceanRuinPieces/OceanRuinPiece/handleDataMarker(String, BlockPos, ServerLevelAccessor, RandomSource, BoundingBox)/if [2/5]", """
                        // CraftBukkit start - transform block to ensure loot table is accessible
                        // level.setBlock(
                        //     pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.WATERLOGGED, Boolean.valueOf(level.getFluidState(pos).is(FluidTags.WATER))), 2
                        // );
                        // BlockEntity blockEntity = level.getBlockEntity(pos);
                        // if (blockEntity instanceof ChestBlockEntity) {
                        //     ((ChestBlockEntity)blockEntity)
                        //         .setLootTable(this.isLarge ? BuiltInLootTables.UNDERWATER_RUIN_BIG : BuiltInLootTables.UNDERWATER_RUIN_SMALL, random.nextLong());
                        // }
                        org.bukkit.craftbukkit.block.CraftChest craftChest = (org.bukkit.craftbukkit.block.CraftChest) org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(level, pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.WATERLOGGED, level.getFluidState(pos).is(FluidTags.WATER)), null);
                        craftChest.setSeed(random.nextLong());
                        craftChest.setLootTable(org.bukkit.craftbukkit.CraftLootTable.minecraftToBukkit(this.isLarge ? BuiltInLootTables.UNDERWATER_RUIN_BIG : BuiltInLootTables.UNDERWATER_RUIN_SMALL));
                        this.placeCraftBlockEntity(level, pos, craftChest, 2);
                        // CraftBukkit end
        """);
    }
}
