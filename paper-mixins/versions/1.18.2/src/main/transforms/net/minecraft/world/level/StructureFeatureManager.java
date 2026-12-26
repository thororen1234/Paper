package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureFeatureManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head StructureFeatureManager/startsForFeature(SectionPos, ConfiguredStructureFeature<?, ?>)", "after StructureFeatureManager/startsForFeature(SectionPos, ConfiguredStructureFeature<?, ?>)/call x", """
                // Paper start - add world option
                return this.startsForFeature(sectionPos, configuredStructureFeature, (ServerLevelAccessor)null);
            }
            public List<StructureStart> startsForFeature(SectionPos sectionPos, ConfiguredStructureFeature<?, ?> configuredStructureFeature, ServerLevelAccessor world) {
                LongSet longSet = (world == null ? this.level : world).getChunk(sectionPos.x(), sectionPos.z(), ChunkStatus.STRUCTURE_REFERENCES).getReferencesForFeature(configuredStructureFeature);
                // Paper end - add world option
        """);
        source.replace("head StructureFeatureManager/getStructureWithPieceAt(BlockPos, ConfiguredStructureFeature<?, ?>)", "before StructureFeatureManager/getStructureWithPieceAt(BlockPos, ConfiguredStructureFeature<?, ?>)/if", """
                // Paper start - add world option
                return this.getStructureWithPieceAt(pos, configuredStructureFeature, (ServerLevelAccessor)null);
            }
            public StructureStart getStructureWithPieceAt(BlockPos pos, ConfiguredStructureFeature<?, ?> configuredStructureFeature, ServerLevelAccessor world) {
                // Paper end - add world option
                for(StructureStart structureStart : this.startsForFeature(SectionPos.of(pos), configuredStructureFeature, world)) { // Paper - add world option
        """);
    }
}
