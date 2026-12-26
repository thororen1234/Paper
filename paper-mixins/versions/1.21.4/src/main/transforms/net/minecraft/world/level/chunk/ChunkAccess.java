package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChunkAccess", "after ChunkAccess/use LightChunk", """
        public abstract class ChunkAccess implements BiomeManager.NoiseBiomeSource, LightChunk, StructureAccess, ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk { // Paper - rewrite chunk system
        """);
        source.replace("ChunkAccess/chunkPos", """
            protected final ChunkPos chunkPos; public final long coordinateKey; public final int locX; public final int locZ; // Paper - cache coordinate key
        """);
        source.replace("ChunkAccess/skyLightSources", """
            // Paper - rewrite chunk system
        """);
        source.insert("after ChunkAccess/sections", """
            // CraftBukkit start - SPIGOT-6814: move to IChunkAccess to account for 1.17 to 1.18 chunk upgrading.
            private static final org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry DATA_TYPE_REGISTRY = new org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry();
            public org.bukkit.craftbukkit.persistence.DirtyCraftPersistentDataContainer persistentDataContainer = new org.bukkit.craftbukkit.persistence.DirtyCraftPersistentDataContainer(ChunkAccess.DATA_TYPE_REGISTRY);
            // CraftBukkit end
            public final Registry<Biome> biomeRegistry; // CraftBukkit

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
        source.replace("ChunkAccess/<init>(ChunkPos, UpgradeData, LevelHeightAccessor, Registry<Biome>, long, LevelChunkSection[], BlendingData)/use chunkPos", """
                this.locX = chunkPos.x; this.locZ = chunkPos.z; // Paper - reduce need for field lookups
                this.chunkPos = chunkPos; this.coordinateKey = ChunkPos.asLong(locX, locZ); // Paper - cache long key
        """);
        source.replace("ChunkAccess/<init>(ChunkPos, UpgradeData, LevelHeightAccessor, Registry<Biome>, long, LevelChunkSection[], BlendingData)/access skyLightSources", """
                // Paper - rewrite chunk system
        """);
        source.replace("before ChunkAccess/<init>(ChunkPos, UpgradeData, LevelHeightAccessor, Registry<Biome>, long, LevelChunkSection[], BlendingData)/use biomeRegistry", "tail ChunkAccess/<init>(ChunkPos, UpgradeData, LevelHeightAccessor, Registry<Biome>, long, LevelChunkSection[], BlendingData)", """
                this.replaceMissingSections(biomeRegistry, this.sections); // Paper - Anti-Xray - make it a non-static method
                this.biomeRegistry = biomeRegistry; // CraftBukkit
                // Paper start - rewrite chunk system
                if (!((Object)this instanceof ImposterProtoChunk)) {
                    this.starlight$setBlockNibbles(ca.spottedleaf.moonrise.patches.starlight.light.StarLightEngine.getFilledEmptyLight(levelHeightAccessor));
                    this.starlight$setSkyNibbles(ca.spottedleaf.moonrise.patches.starlight.light.StarLightEngine.getFilledEmptyLight(levelHeightAccessor));
                }
                // Paper end - rewrite chunk system
                // Paper start - get block chunk optimisation
                this.minSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection(levelHeightAccessor);
                this.maxSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMaxSection(levelHeightAccessor);
                // Paper end - get block chunk optimisation
        """);
        source.replace("before ChunkAccess/replaceMissingSections(Registry<Biome>, LevelChunkSection[])", "after ChunkAccess/replaceMissingSections(Registry<Biome>, LevelChunkSection[])/sections", """
            private void replaceMissingSections(Registry<Biome> biomeRegistry, LevelChunkSection[] sections) { // Paper - Anti-Xray - make it a non-static method
        """);
        source.replace("ChunkAccess/replaceMissingSections(Registry<Biome>, LevelChunkSection[])/assignment", """
                        sections[i] = new LevelChunkSection(biomeRegistry, this.levelHeightAccessor instanceof net.minecraft.world.level.Level ? (net.minecraft.world.level.Level) this.levelHeightAccessor : null, this.chunkPos, this.levelHeightAccessor.getSectionYFromSectionIndex(i)); // Paper - Anti-Xray - Add parameters
        """);
        source.insert("before ChunkAccess/setBlockState(BlockPos, BlockState, boolean)", """
            public abstract BlockState getBlockState(final int x, final int y, final int z); // Paper
        """);
        source.insert("after ChunkAccess/tryMarkSaved()/assignment", """
                    this.persistentDataContainer.dirty(false); // CraftBukkit - SPIGOT-6814: chunk was saved, pdc is no longer dirty
        """);
        source.replace("head ChunkAccess/isUnsaved()", "tail ChunkAccess/isUnsaved()", """
                return this.unsaved || this.persistentDataContainer.dirty(); // CraftBukkit - SPIGOT-6814: chunk is unsaved if pdc was mutated
        """);
        source.insert("before ChunkAccess/getNoiseBiome(int, int, int)/try", """
                // Paper start - get block chunk optimisation
                int sectionY = (y >> 2) - this.minSection;
                int rel = y & 3;

                final LevelChunkSection[] sections = this.sections;

                if (sectionY < 0) {
                    sectionY = 0;
                    rel = 0;
                } else if (sectionY >= sections.length) {
                    sectionY = sections.length - 1;
                    rel = 3;
                }

                return sections[sectionY].getNoiseBiome(x & 3, rel, z & 3);
                // Paper end - get block chunk optimisation
            }
            // CraftBukkit start
            public void setBiome(int i, int j, int k, Holder<Biome> biome) {
        """);
        source.replace("before ChunkAccess/getNoiseBiome(int, int, int)/call getMinY", "after ChunkAccess/getNoiseBiome(int, int, int)/throw", """
                    int l = QuartPos.fromBlock(this.getMinY());
                    int i1 = l + QuartPos.fromBlock(this.getHeight()) - 1;
                    int j1 = Mth.clamp(j, l, i1);
                    int k1 = this.getSectionIndex(QuartPos.toBlock(j1));

                    this.sections[k1].setBiome(i & 3, j1 & 3, k & 3, biome);
                } catch (Throwable throwable) {
                    CrashReport crashreport = CrashReport.forThrowable(throwable, "Setting biome");
                    CrashReportCategory crashreportsystemdetails = crashreport.addCategory("Biome being set");

                    crashreportsystemdetails.setDetail("Location", () -> {
                        return CrashReportCategory.formatLocation(this, i, j, k);
                    });
                    throw new ReportedException(crashreport);
        """);
        source.insert("after ChunkAccess/getNoiseBiome(int, int, int)", """
            // CraftBukkit end
        """);
        source.replace("head ChunkAccess/initializeLightSources()", "tail ChunkAccess/initializeLightSources()", """
                // Paper - rewrite chunk system
        """);
        source.replace("head ChunkAccess/getSkyLightSources()/block", "tail ChunkAccess/getSkyLightSources()", """
                return null; // Paper - rewrite chunk system
        """);
    }
}
