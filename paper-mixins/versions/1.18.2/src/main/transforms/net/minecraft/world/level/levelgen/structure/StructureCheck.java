package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureCheck implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("StructureCheck/dimension", """
            private final ResourceKey<net.minecraft.world.level.dimension.LevelStem> dimension; // Paper - fix missing CB diff
        """);
        source.replace("before StructureCheck/<init>(ChunkScanAccess, RegistryAccess, StructureManager, ResourceKey<Level>, ChunkGenerator, LevelHeightAccessor, BiomeSource, long, DataFixer)", "head StructureCheck/<init>(ChunkScanAccess, RegistryAccess, StructureManager, ResourceKey<Level>, ChunkGenerator, LevelHeightAccessor, BiomeSource, long, DataFixer)", """
            public StructureCheck(ChunkScanAccess chunkIoWorker, RegistryAccess registryManager, StructureManager structureManager, ResourceKey<net.minecraft.world.level.dimension.LevelStem> worldKey, ChunkGenerator chunkGenerator, LevelHeightAccessor world, BiomeSource biomeSource, long seed, DataFixer dataFixer) { // Paper - fix missing CB diff
        """);
        source.replace("before StructureCheck/tryLoadFromStorage(ChunkPos, ConfiguredStructureFeature<?, ?>, boolean, long)/assignment", "before StructureCheck/tryLoadFromStorage(ChunkPos, ConfiguredStructureFeature<?, ?>, boolean, long)/var12", """
                            compoundTag2 = ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.CHUNK, compoundTag, i, net.minecraft.SharedConstants.getCurrentVersion().getWorldVersion()); // Paper - replace chunk converter
        """);
    }
}
