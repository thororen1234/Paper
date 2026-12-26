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
                                    // Paper end - Fix NBT pieces overriding a block entity during worldgen deadlock
        """);
        source.replace("StructureTemplate/placeInWorld(ServerLevelAccessor, BlockPos, BlockPos, StructurePlaceSettings, RandomSource, int)/call setChanged", """
                                        // Paper start - Fix NBT pieces overriding a block entity during worldgen deadlock
                                        if (!(world instanceof net.minecraft.world.level.WorldGenLevel)) {
                                            tileentity.setChanged();
                                        }
                                        // Paper end - Fix NBT pieces overriding a block entity during worldgen deadlock
        """);
        source.replace("StructureTemplate/createEntityIgnoreException(ServerLevelAccessor, CompoundTag)/return",
        //? if >= 1.21.3 {
            """
                    return EntityType.create(nbt, world.getLevel(), EntitySpawnReason.STRUCTURE, true); // Paper - Don't fire sync event during generation
        """);
        source.replace("StructureTemplate/Palette/cache",
        //?} else {
        /*    """
                    return EntityType.create(nbt, world.getLevel(), true); // Paper - Don't fire sync event during generation
        """);
        source.replace("after StructureTemplate/Palette/blocks", "after StructureTemplate/Palette/cache",
        *///?}
            """
                private final Map<Block, List<StructureTemplate.StructureBlockInfo>> cache = Maps.newConcurrentMap(); // Paper - Fix CME due to this collection being shared across threads
        """);
    }
}
