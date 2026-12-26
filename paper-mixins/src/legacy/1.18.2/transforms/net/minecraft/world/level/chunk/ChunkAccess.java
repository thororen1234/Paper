package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ChunkAccess/chunkPos", """
            protected final ChunkPos chunkPos; public final long coordinateKey; public final int locX; public final int locZ; // Paper - cache coordinate key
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
                this.locX = pos.x; this.locZ = pos.z; // Paper - reduce need for field lookups
                this.chunkPos = pos; this.coordinateKey = ChunkPos.asLong(locX, locZ); // Paper - cache long key
        """);
        //? if >= 1.19.4 {
        source.replace("ChunkAccess/<init>(ChunkPos, UpgradeData, LevelHeightAccessor, Registry<Biome>, long, LevelChunkSection[], BlendingData)/call replaceMissingSections", """
                ChunkAccess.replaceMissingSections(heightLimitView, biome, this.sections, pos); // Paper - Anti-Xray - Add parameters
        """);
        source.replace("before ChunkAccess/replaceMissingSections(LevelHeightAccessor, Registry<Biome>, LevelChunkSection[])", "head ChunkAccess/replaceMissingSections(LevelHeightAccessor, Registry<Biome>, LevelChunkSection[])", """
            // Paper start - Anti-Xray - Add parameters
            private static void replaceMissingSections(LevelHeightAccessor world, Registry<Biome> biome, LevelChunkSection[] sectionArray, ChunkPos pos) {
        """);
        //?}
        source.replace("after ChunkAccess/replaceMissingSections(LevelHeightAccessor, Registry<Biome>, LevelChunkSection[])/equal_to", "after ChunkAccess/replaceMissingSections(LevelHeightAccessor, Registry<Biome>, LevelChunkSection[])/assignment",
        //? if >= 1.19.4 {
            """
                        sectionArray[i] = new LevelChunkSection(world.getSectionYFromSectionIndex(i), biome, pos, world instanceof net.minecraft.world.level.Level ? (net.minecraft.world.level.Level) world : null);
                        // Paper end
        """);
        //?} else {
        /*    """
                        sectionArray[i] = new LevelChunkSection(world.getSectionYFromSectionIndex(i), biome, null, world instanceof net.minecraft.world.level.Level ? (net.minecraft.world.level.Level) world : null); // Paper - Anti-Xray - Add parameters
        """);
        *///?}
        source.insert("before ChunkAccess/setBlockState(BlockPos, BlockState, boolean)", """
            public abstract BlockState getBlockState(final int x, final int y, final int z); // Paper
        """);
        //? if < 1.19.4 {
        /*source.insert("after ChunkAccess/getHeightAccessorForGeneration()", """
            public void setLastSaved(long ticks) {} // Paper
        """);
        *///?}
    }
}
