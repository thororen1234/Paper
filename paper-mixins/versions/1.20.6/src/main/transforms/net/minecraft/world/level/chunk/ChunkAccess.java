package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ChunkAccess/chunkPos", """
            protected final ChunkPos chunkPos; public final long coordinateKey; public final int locX; public final int locZ; // Paper - cache coordinate key
        """);
        source.replace("after ChunkAccess/heightmaps", "after ChunkAccess/skyLightSources", """
            // Paper - starlight - remove skyLightSources
        """);
        source.replace("after ChunkAccess/persistentDataContainer", "before ChunkAccess/<init>(ChunkPos, UpgradeData, LevelHeightAccessor, Registry<Biome>, long, LevelChunkSection[], BlendingData)", """
            // CraftBukkit end
            // Paper start - rewrite light engine
            private volatile ca.spottedleaf.starlight.common.light.SWMRNibbleArray[] blockNibbles;

            private volatile ca.spottedleaf.starlight.common.light.SWMRNibbleArray[] skyNibbles;

            private volatile boolean[] skyEmptinessMap;

            private volatile boolean[] blockEmptinessMap;

            public ca.spottedleaf.starlight.common.light.SWMRNibbleArray[] getBlockNibbles() {
                return this.blockNibbles;
            }

            public void setBlockNibbles(final ca.spottedleaf.starlight.common.light.SWMRNibbleArray[] nibbles) {
                this.blockNibbles = nibbles;
            }

            public ca.spottedleaf.starlight.common.light.SWMRNibbleArray[] getSkyNibbles() {
                return this.skyNibbles;
            }

            public void setSkyNibbles(final ca.spottedleaf.starlight.common.light.SWMRNibbleArray[] nibbles) {
                this.skyNibbles = nibbles;
            }

            public boolean[] getSkyEmptinessMap() {
                return this.skyEmptinessMap;
            }

            public void setSkyEmptinessMap(final boolean[] emptinessMap) {
                this.skyEmptinessMap = emptinessMap;
            }

            public boolean[] getBlockEmptinessMap() {
                return this.blockEmptinessMap;
            }

            public void setBlockEmptinessMap(final boolean[] emptinessMap) {
                this.blockEmptinessMap = emptinessMap;
            }
            // Paper end - rewrite light engine

        """);
        source.replace("head ChunkAccess/<init>(ChunkPos, UpgradeData, LevelHeightAccessor, Registry<Biome>, long, LevelChunkSection[], BlendingData)", "after ChunkAccess/<init>(ChunkPos, UpgradeData, LevelHeightAccessor, Registry<Biome>, long, LevelChunkSection[], BlendingData)/use pos", """
                // Paper start - rewrite light engine
                if (!(this instanceof ImposterProtoChunk)) {
                    this.setBlockNibbles(ca.spottedleaf.starlight.common.light.StarLightEngine.getFilledEmptyLight(heightLimitView));
                    this.setSkyNibbles(ca.spottedleaf.starlight.common.light.StarLightEngine.getFilledEmptyLight(heightLimitView));
                }
                // Paper end - rewrite light engine
                this.locX = pos.x; this.locZ = pos.z; // Paper - reduce need for field lookups
                this.chunkPos = pos; this.coordinateKey = ChunkPos.asLong(locX, locZ); // Paper - cache long key
        """);
        source.replace("before ChunkAccess/<init>(ChunkPos, UpgradeData, LevelHeightAccessor, Registry<Biome>, long, LevelChunkSection[], BlendingData)/new ChunkSkyLightSources", "before ChunkAccess/<init>(ChunkPos, UpgradeData, LevelHeightAccessor, Registry<Biome>, long, LevelChunkSection[], BlendingData)/not_equal_to", """
                // Paper - starlight - remove skyLightSources
        """);
        source.replace("ChunkAccess/<init>(ChunkPos, UpgradeData, LevelHeightAccessor, Registry<Biome>, long, LevelChunkSection[], BlendingData)/call replaceMissingSections", """
                this.replaceMissingSections(biomeRegistry, this.sections); // Paper - Anti-Xray - make it a non-static method
        """);
        source.replace("before ChunkAccess/replaceMissingSections(Registry<Biome>, LevelChunkSection[])", "head ChunkAccess/replaceMissingSections(Registry<Biome>, LevelChunkSection[])", """
            private void replaceMissingSections(Registry<Biome> biomeRegistry, LevelChunkSection[] sectionArray) { // Paper - Anti-Xray - static -> non-static
        """);
        source.replace("after ChunkAccess/replaceMissingSections(Registry<Biome>, LevelChunkSection[])/equal_to", "after ChunkAccess/replaceMissingSections(Registry<Biome>, LevelChunkSection[])/assignment", """
                        sectionArray[i] = new LevelChunkSection(biomeRegistry, this.levelHeightAccessor instanceof net.minecraft.world.level.Level ? (net.minecraft.world.level.Level) this.levelHeightAccessor : null, this.chunkPos, this.levelHeightAccessor.getSectionYFromSectionIndex(i)); // Paper start - Anti-Xray - Add parameters
        """);
        source.insert("before ChunkAccess/setBlockState(BlockPos, BlockState, boolean)", """
            public abstract BlockState getBlockState(final int x, final int y, final int z); // Paper
        """);
        source.replace("head ChunkAccess/initializeLightSources()", "tail ChunkAccess/initializeLightSources()", """
                // Paper - starlight - remove skyLightSources
        """);
        source.replace("head ChunkAccess/getSkyLightSources()/block", "tail ChunkAccess/getSkyLightSources()", """
                return null; // Paper - starlight - remove skyLightSources
        """);
    }
}
