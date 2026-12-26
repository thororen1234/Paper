package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.structures;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DesertPyramidStructure implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DesertPyramidStructure/placeSuspiciousSand(BoundingBox, WorldGenLevel, BlockPos)/call setBlock", """
                    // CraftBukkit start
                    if (level instanceof org.bukkit.craftbukkit.util.TransformerLevelAccessor transformerAccessor && transformerAccessor.canTransformBlocks()) {
                        // todo never called cause it's called in afterPlace after the whole capture logic
                        org.bukkit.craftbukkit.block.CraftBrushableBlock brushableState = (org.bukkit.craftbukkit.block.CraftBrushableBlock) org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(level, blockPos, Blocks.SUSPICIOUS_SAND.defaultBlockState(), null);
                        brushableState.setLootTable(org.bukkit.craftbukkit.CraftLootTable.minecraftToBukkit(BuiltInLootTables.DESERT_PYRAMID_ARCHAEOLOGY));
                        brushableState.setSeed(blockPos.asLong());
                        transformerAccessor.setCraftBlock(blockPos, brushableState, Block.UPDATE_CLIENTS);
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
