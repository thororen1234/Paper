package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChunkAccess", "head ChunkAccess", """
        public abstract class ChunkAccess implements BlockGetter, BiomeManager.NoiseBiomeSource, LightChunk, StructureAccess, ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk { // Paper - rewrite chunk system
        """);
        source.replace("ChunkAccess/chunkPos", """
            protected final ChunkPos chunkPos; public final long coordinateKey; public final int locX; public final int locZ; // Paper - cache coordinate key
        """);
        source.replace("after ChunkAccess/heightmaps", "after ChunkAccess/skyLightSources", """
            // Paper - rewrite chunk system
        """);
        source.insert("before ChunkAccess/<init>(ChunkPos, UpgradeData, LevelHeightAccessor, Registry<Biome>, long, LevelChunkSection[], BlendingData)", """
            // Paper start - rewrite chunk system
            private volatile ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] blockNibbles;
            private volatile ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] skyNibbles;
            private volatile boolean[] skyEmptinessMap;
            private volatile boolean[] blockEmptinessMap;

            @Override
            public ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] starlight$getBlockNibbles() {
                return this.blockNibbles;
            }

            @Override
            public void starlight$setBlockNibbles(final ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] nibbles) {
                this.blockNibbles = nibbles;
            }

            @Override
            public ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] starlight$getSkyNibbles() {
                return this.skyNibbles;
            }

            @Override
            public void starlight$setSkyNibbles(final ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] nibbles) {
                this.skyNibbles = nibbles;
            }

            @Override
            public boolean[] starlight$getSkyEmptinessMap() {
                return this.skyEmptinessMap;
            }

            @Override
            public void starlight$setSkyEmptinessMap(final boolean[] emptinessMap) {
                this.skyEmptinessMap = emptinessMap;
            }

            @Override
            public boolean[] starlight$getBlockEmptinessMap() {
                return this.blockEmptinessMap;
            }

            @Override
            public void starlight$setBlockEmptinessMap(final boolean[] emptinessMap) {
                this.blockEmptinessMap = emptinessMap;
            }
            // Paper end - rewrite chunk system
            // Paper start - get block chunk optimisation
            private final int minSection;
            private final int maxSection;
            // Paper end - get block chunk optimisation

        """);
        source.replace("head ChunkAccess/<init>(ChunkPos, UpgradeData, LevelHeightAccessor, Registry<Biome>, long, LevelChunkSection[], BlendingData)", "after ChunkAccess/<init>(ChunkPos, UpgradeData, LevelHeightAccessor, Registry<Biome>, long, LevelChunkSection[], BlendingData)/use pos", """
                this.locX = pos.x; this.locZ = pos.z; // Paper - reduce need for field lookups
                this.chunkPos = pos; this.coordinateKey = ChunkPos.asLong(locX, locZ); // Paper - cache long key
        """);
        source.replace("before ChunkAccess/<init>(ChunkPos, UpgradeData, LevelHeightAccessor, Registry<Biome>, long, LevelChunkSection[], BlendingData)/new ChunkSkyLightSources", "before ChunkAccess/<init>(ChunkPos, UpgradeData, LevelHeightAccessor, Registry<Biome>, long, LevelChunkSection[], BlendingData)/not_equal_to", """
                // Paper - rewrite chunk system
        """);
        source.replace("ChunkAccess/<init>(ChunkPos, UpgradeData, LevelHeightAccessor, Registry<Biome>, long, LevelChunkSection[], BlendingData)/call replaceMissingSections", """
                this.replaceMissingSections(biomeRegistry, this.sections); // Paper - Anti-Xray - make it a non-static method
        """);
        source.insert("tail ChunkAccess/<init>(ChunkPos, UpgradeData, LevelHeightAccessor, Registry<Biome>, long, LevelChunkSection[], BlendingData)", """
                // Paper start - rewrite chunk system
                if (!((Object)this instanceof ImposterProtoChunk)) {
                    this.starlight$setBlockNibbles(ca.spottedleaf.moonrise.patches.starlight.light.StarLightEngine.getFilledEmptyLight(heightLimitView));
                    this.starlight$setSkyNibbles(ca.spottedleaf.moonrise.patches.starlight.light.StarLightEngine.getFilledEmptyLight(heightLimitView));
                }
                // Paper end - rewrite chunk system
                // Paper start - get block chunk optimisation
                this.minSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection(levelHeightAccessor);
                this.maxSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMaxSection(levelHeightAccessor);
                // Paper end - get block chunk optimisation
        """);
        source.replace("before ChunkAccess/replaceMissingSections(Registry<Biome>, LevelChunkSection[])", "head ChunkAccess/replaceMissingSections(Registry<Biome>, LevelChunkSection[])", """
            private void replaceMissingSections(Registry<Biome> biomeRegistry, LevelChunkSection[] sectionArray) { // Paper - Anti-Xray - make it a non-static method
        """);
        source.replace("after ChunkAccess/replaceMissingSections(Registry<Biome>, LevelChunkSection[])/equal_to", "after ChunkAccess/replaceMissingSections(Registry<Biome>, LevelChunkSection[])/assignment", """
                        sectionArray[i] = new LevelChunkSection(biomeRegistry, this.levelHeightAccessor instanceof net.minecraft.world.level.Level ? (net.minecraft.world.level.Level) this.levelHeightAccessor : null, this.chunkPos, this.levelHeightAccessor.getSectionYFromSectionIndex(i)); // Paper - Anti-Xray - Add parameters
        """);
        source.insert("before ChunkAccess/setBlockState(BlockPos, BlockState, boolean)", """
            public abstract BlockState getBlockState(final int x, final int y, final int z); // Paper
        """);
        source.replace("before ChunkAccess/getNoiseBiome(int, int, int)/try", "after ChunkAccess/getNoiseBiome(int, int, int)/k1", """
                // Paper start - get block chunk optimisation
                int sectionY = (biomeY >> 2) - this.minSection;
                int rel = biomeY & 3;
        """);
        source.replace("before ChunkAccess/getNoiseBiome(int, int, int)/and", "after ChunkAccess/getNoiseBiome(int, int, int)/call addCategory", """
                final LevelChunkSection[] sections = this.sections;
        """);
        source.replace("before ChunkAccess/getNoiseBiome(int, int, int)/call setDetail", "after ChunkAccess/getNoiseBiome(int, int, int)/throw", """
                if (sectionY < 0) {
                    sectionY = 0;
                    rel = 0;
                } else if (sectionY >= sections.length) {
                    sectionY = sections.length - 1;
                    rel = 3;
        """);
        source.insert("tail ChunkAccess/getNoiseBiome(int, int, int)", """

                return sections[sectionY].getNoiseBiome(biomeX & 3, rel, biomeZ & 3);
                // Paper end - get block chunk optimisation
        """);
        source.replace("head ChunkAccess/initializeLightSources()", "tail ChunkAccess/initializeLightSources()", """
                // Paper - rewrite chunk system
        """);
        source.replace("head ChunkAccess/getSkyLightSources()/block", "tail ChunkAccess/getSkyLightSources()", """
                return null; // Paper - rewrite chunk system
        """);
    }
}
