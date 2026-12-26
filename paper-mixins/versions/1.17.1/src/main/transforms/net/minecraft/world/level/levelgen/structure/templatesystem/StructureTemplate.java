package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.templatesystem;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureTemplate implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before StructureTemplate/placeInWorld(ServerLevelAccessor, BlockPos, BlockPos, StructurePlaceSettings, Random, int)/call load", """
                                            tileentity.isLoadingStructure = true; // Paper
        """);
        source.insert("after StructureTemplate/placeInWorld(ServerLevelAccessor, BlockPos, BlockPos, StructurePlaceSettings, Random, int)/call load", """
                                            tileentity.isLoadingStructure = false; // Paper
        """);
    }
}
