package io.papermc.paper.transforms.net.minecraft.util.worldupdate;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldUpgrader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WorldUpgrader/<init>(LevelStorageSource.LevelStorageAccess, DataFixer, RegistryAccess, boolean, boolean)/call map", """
                this.levels = java.util.stream.Stream.of(levelStorage.dimensionType).map(Registries::levelStemToLevel).collect(Collectors.toUnmodifiableSet()); // CraftBukkit
        """);
        source.replace("WorldUpgrader/ChunkUpgrader/tryProcessOnePosition(ChunkStorage, ChunkPos, ResourceKey<Level>)/use chunkGenerator", """
                            Registries.levelToLevelStem(dimension), () -> WorldUpgrader.this.overworldDataStorage, compoundTag, chunkGenerator.getTypeNameForDataFixer(), chunkPos, null // CraftBukkit
        """);
    }
}
