package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.templatesystem;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureTemplate implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StructureTemplate/placeInWorld(ServerLevelAccessor, BlockPos, BlockPos, StructurePlaceSettings, RandomSource, int)/call tryClear", """
                                    // Paper start - Fix NBT pieces overriding a block entity during worldgen deadlock
                                    if (!(world instanceof net.minecraft.world.level.WorldGenLevel)) {
                                        Clearable.tryClear(tileentity);
                                    }
                                    // Paper end
        """);
        source.insert("before StructureTemplate/placeInWorld(ServerLevelAccessor, BlockPos, BlockPos, StructurePlaceSettings, RandomSource, int)/call load", """
                                            tileentity.isLoadingStructure = true; // Paper
        """);
        source.insert("after StructureTemplate/placeInWorld(ServerLevelAccessor, BlockPos, BlockPos, StructurePlaceSettings, RandomSource, int)/call load", """
                                            tileentity.isLoadingStructure = false; // Paper
        """);
        source.replace("StructureTemplate/placeInWorld(ServerLevelAccessor, BlockPos, BlockPos, StructurePlaceSettings, RandomSource, int)/call setChanged", """
                                        // Paper start - Fix NBT pieces overriding a block entity during worldgen deadlock
                                        if (!(world instanceof net.minecraft.world.level.WorldGenLevel)) {
                                            tileentity.setChanged();
                                        }
                                        // Paper end
        """);
        source.replace("after StructureTemplate/Palette/blocks", "after StructureTemplate/Palette/cache", """
                private final Map<Block, List<StructureTemplate.StructureBlockInfo>> cache = Maps.newConcurrentMap(); // Paper
        """);
    }
}
