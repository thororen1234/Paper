package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.structures;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DesertPyramidStructure implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DesertPyramidStructure/placeSuspiciousSand(BoundingBox, WorldGenLevel, BlockPos)/use Blocks", """
                    // CraftBukkit start
                    if (worldGenLevel instanceof org.bukkit.craftbukkit.util.TransformerGeneratorAccess transformerAccess) {
                        org.bukkit.craftbukkit.block.CraftBrushableBlock brushableState = (org.bukkit.craftbukkit.block.CraftBrushableBlock) org.bukkit.craftbukkit.block.CraftBlockStates.getBlockState(worldGenLevel, pos, Blocks.SUSPICIOUS_SAND.defaultBlockState(), null);
                        brushableState.setLootTable(org.bukkit.craftbukkit.CraftLootTable.minecraftToBukkit(BuiltInLootTables.DESERT_PYRAMID_ARCHAEOLOGY));
                        brushableState.setSeed(pos.asLong());
                        transformerAccess.setCraftBlock(pos, brushableState, 2);
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
