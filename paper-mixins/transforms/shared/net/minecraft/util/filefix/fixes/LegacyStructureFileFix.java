package io.papermc.paper.transforms.net.minecraft.util.filefix.fixes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LegacyStructureFileFix implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LegacyStructureFileFix/extractAndStoreLegacyStructureData(Dynamic<Tag>, List<LegacyStructureFileFix.DimensionFixEntry>, UpgradeProgress)/call getChunkDataFixContextTag", """
                    CompoundTag dataFixContext = ChunkMap.getChunkDataFixContextTag(dimensionKey, generatorIdentifier, ResourceKey.create(Registries.LEVEL_STEM, dimensionKey.identifier())); // Paper - pass level stem
        """);
    }
}
