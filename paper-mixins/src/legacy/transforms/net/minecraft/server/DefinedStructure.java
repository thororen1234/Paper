package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DefinedStructure implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.12.2 {
            "before DefinedStructure/a(World, BlockPosition, DefinedStructureProcessor, DefinedStructureInfo, int)/call load",
            //?} else {
            /*"before DefinedStructure/a(World, BlockPosition, DefinedStructureProcessor, DefinedStructureInfo, int)/call a [5/9]",
            *///?}
            """
                                        tileentity.isLoadingStructure = true; // Paper
        """);
        source.insert("tail DefinedStructure/a(World, BlockPosition, DefinedStructureProcessor, DefinedStructureInfo, int)/block [10/16]", """
                                        tileentity.isLoadingStructure = false; // Paper
        """);
        source.replace("before DefinedStructure/a/a(int)/return", "tail DefinedStructure/a/a(int)", """
                    return iblockdata == null ? a : iblockdata; // Paper - decompile error - Blocks.AIR.getBlockData()
        """);
    }
}
