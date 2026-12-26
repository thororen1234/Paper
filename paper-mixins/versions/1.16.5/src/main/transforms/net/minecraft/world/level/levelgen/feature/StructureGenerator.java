package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.feature;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StructureGenerator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after StructureGenerator/w", "after StructureGenerator/x", """
            private static final Map<MinecraftKey, MinecraftKey> x = ImmutableMap.<MinecraftKey, MinecraftKey>builder().put(new MinecraftKey("nvi"), StructureGenerator.w).put(new MinecraftKey("pcp"), StructureGenerator.w).put(new MinecraftKey("bastionremnant"), StructureGenerator.w).put(new MinecraftKey("runtime"), StructureGenerator.w).build(); // Paper - decompile fix
        """);
        source.replace("before StructureGenerator/a(String, F, WorldGenStage.Decoration)/return", "tail StructureGenerator/a(String, F, WorldGenStage.Decoration)", """
                return (F) IRegistry.<StructureGenerator<?>>a(IRegistry.STRUCTURE_FEATURE, s.toLowerCase(Locale.ROOT), f0); // Paper - decomp fix
        """);
        source.replace("StructureGenerator/getNearestGeneratedFeature(IWorldReader, StructureManager, BlockPosition, int, boolean, long, StructureSettingsFeature)/ichunkaccess", """
                                    if (!iworldreader.getWorldBorder().isChunkInBounds(chunkcoordintpair.x, chunkcoordintpair.z)) { continue; } // Paper
                                    // Paper start - seed based feature search
                                    IChunkAccess ichunkaccess = null;
                                    if (structuremanager.getWorld().paperConfig.seedBasedFeatureSearch) {
                                        BiomeBase biomeBase = structuremanager.getWorld().getBiomeManager().getBiome(new BlockPosition(chunkcoordintpair.getBlockX() + 9, 0, chunkcoordintpair.getBlockZ() + 9));
                                        if (!biomeBase.e().a(this)) {
                                            continue;
                                        }
                                        if (!structuremanager.getWorld().paperConfig.seedBasedFeatureSearchLoadsChunks) {
                                            ichunkaccess = structuremanager.getWorld().getChunkIfLoaded(chunkcoordintpair.x, chunkcoordintpair.z);
                                            if (ichunkaccess == null) {
                                                return chunkcoordintpair.asPosition().add(8, blockposition.getY(), 8);
                                            }
                                        }
                                    }
                                    if (ichunkaccess == null) {
                                        ichunkaccess = iworldreader.getChunkAt(chunkcoordintpair.x, chunkcoordintpair.z, ChunkStatus.STRUCTURE_STARTS);
                                    }
                                    // Paper end
        """);
    }
}
