package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.structures;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class OceanRuinPieces implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before OceanRuinPieces/OceanRuinPiece/handleDataMarker(String, BlockPos, ServerLevelAccessor, RandomSource, BoundingBox)/call setBlock [1/3]", "after OceanRuinPieces/OceanRuinPiece/handleDataMarker(String, BlockPos, ServerLevelAccessor, RandomSource, BoundingBox)/if [2/5]", """
                        // CraftBukkit start - transform block to ensure loot table is accessible
                        // level.setBlock(
                        //     position,
                        //     Blocks.CHEST.defaultBlockState().setValue(ChestBlock.WATERLOGGED, level.getFluidState(position).is(FluidTags.WATER)),
                        //     Block.UPDATE_CLIENTS
                        // );
                        // if (level.getBlockEntity(position) instanceof ChestBlockEntity chestBlockEntity) {
                        //     chestBlockEntity.setLootTable(
                        //         this.isLarge ? BuiltInLootTables.UNDERWATER_RUIN_BIG : BuiltInLootTables.UNDERWATER_RUIN_SMALL, random.nextLong()
                        //     );
                        // }
                        org.bukkit.craftbukkit.block.CraftChest craftChest = (org.bukkit.craftbukkit.block.CraftChest) org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(level, position, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.WATERLOGGED, level.getFluidState(position).is(FluidTags.WATER)), null);
                        craftChest.setSeed(random.nextLong());
                        craftChest.setLootTable(org.bukkit.craftbukkit.CraftLootTable.minecraftToBukkit(this.isLarge ? BuiltInLootTables.UNDERWATER_RUIN_BIG : BuiltInLootTables.UNDERWATER_RUIN_SMALL));
                        this.placeCraftBlockEntity(level, position, craftChest, Block.UPDATE_CLIENTS);
                        // CraftBukkit end
        """);
    }
}
