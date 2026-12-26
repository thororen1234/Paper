package io.papermc.paper.transforms.net.minecraft.util.worldupdate;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldUpgrader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("WorldUpgrader/getDataFixContextTag(Registry<LevelStem>, ResourceKey<Level>)/call getTypeNameForDataFixer", """
                    return ChunkMap.getChunkDataFixContextTag(dimension, generator.getTypeNameForDataFixer(), Registries.levelToLevelStem(dimension)); // Paper - pass level stem
            """);
        } else {
            source.replace("WorldUpgrader/getDataFixContextTag(HolderGetter<LevelStem>, ResourceKey<Level>)/call getTypeNameForDataFixer", """
                    return ChunkMap.getChunkDataFixContextTag(dimension, generator.getTypeNameForDataFixer(), Registries.levelToLevelStem(dimension)); // Paper - pass level stem
            """);
        }
    }
}
