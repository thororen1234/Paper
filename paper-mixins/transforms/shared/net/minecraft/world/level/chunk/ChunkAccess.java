package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkAccess implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ChunkAccess/use LightChunk", """
        public abstract class ChunkAccess implements LightChunk, StructureAccess, BiomeResolver, ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk { // Paper - rewrite chunk system
        """);
        source.replace("ChunkAccess/chunkPos", """
            protected final ChunkPos chunkPos; public final long coordinateKey; public final int locX; public final int locZ; // Paper - cache coordinate key
        """);
        source.replace("ChunkAccess/skyLightSources", "    // Paper - rewrite chunk system\n");
        source.insert("after ChunkAccess/sections", """
            // CraftBukkit start - SPIGOT-6814: move to ChunkAccess to account for 1.17 to 1.18 chunk upgrading.
            private static final org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry DATA_TYPE_REGISTRY = new org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry();
            public org.bukkit.craftbukkit.persistence.DirtyCraftPersistentDataContainer persistentDataContainer = new org.bukkit.craftbukkit.persistence.DirtyCraftPersistentDataContainer(ChunkAccess.DATA_TYPE_REGISTRY);
            // CraftBukkit end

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
            // Paper start - getblock optimisations - cache world height/sections
            private final int minY;
            private final int height;
            private final int maxY;
            private final int minSectionY;
            private final int maxSectionY;
            private final int sectionsCount;
            // Paper end - getblock optimisations - cache world height/sections
        """);
        source.replace("ChunkAccess/<init>(ChunkPos, UpgradeData, LevelHeightAccessor, PalettedContainerFactory, long, LevelChunkSection @Nullable [], BlendingData)/use chunkPos", """
                // Paper start - getblock optimisations - cache world height/sections
                this.minY = levelHeightAccessor.getMinY();
                this.height = levelHeightAccessor.getHeight();
                this.maxY = this.minY + this.height - 1;
                this.minSectionY = this.minY >> 4;
                this.maxSectionY = this.maxY >> 4;
                this.sectionsCount = this.maxSectionY - this.minSectionY + 1;
                // Paper end - getblock optimisations - cache world height/sections
                this.locX = chunkPos.x(); this.locZ = chunkPos.z(); // Paper - reduce need for field lookups
                this.chunkPos = chunkPos; this.coordinateKey = ChunkPos.pack(this.locX, this.locZ); // Paper - cache long key
        """);
        source.replace("ChunkAccess/<init>(ChunkPos, UpgradeData, LevelHeightAccessor, PalettedContainerFactory, long, LevelChunkSection @Nullable [], BlendingData)/use this [8/12]", """
                // Paper - rewrite chunk system
        """);
        source.replace("ChunkAccess/<init>(ChunkPos, UpgradeData, LevelHeightAccessor, PalettedContainerFactory, long, LevelChunkSection @Nullable [], BlendingData)/call replaceMissingSections", """
                this.replaceMissingSections(containerFactory, this.sections); // Paper - Anti-Xray - make it a non-static method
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
        source.replace("ChunkAccess/replaceMissingSections(PalettedContainerFactory, LevelChunkSection[])/sections", """
            private void replaceMissingSections(final PalettedContainerFactory containerFactory, final LevelChunkSection[] sections) { // Paper - Anti-Xray - make it a non-static method
        """);
        source.replace("ChunkAccess/replaceMissingSections(PalettedContainerFactory, LevelChunkSection[])/new LevelChunkSection", """
                        sections[i] = new LevelChunkSection(containerFactory, this.levelHeightAccessor instanceof net.minecraft.world.level.Level ? (net.minecraft.world.level.Level) this.levelHeightAccessor : null, this.chunkPos, this.levelHeightAccessor.getSectionYFromSectionIndex(i)); // Paper - Anti-Xray - Add parameters
        """);
        source.insert("before ChunkAccess/setBlockState(BlockPos, BlockState)", """
            public abstract BlockState getBlockState(final int x, final int y, final int z); // Paper

        """);
        source.insert("after ChunkAccess/tryMarkSaved()/assignment", """
                    this.persistentDataContainer.dirty(false); // CraftBukkit - SPIGOT-6814: chunk was saved, pdc is no longer dirty
        """);
        source.replace("ChunkAccess/isUnsaved()/use this", """
                return this.unsaved || this.persistentDataContainer.dirty(); // CraftBukkit - SPIGOT-6814: chunk is unsaved if pdc was mutated
        """);
        source.replace("ChunkAccess/getMinY()/call getMinY", "        return this.minY; // Paper - getblock optimisations - cache world height/sections\n");
        source.replace("ChunkAccess/getHeight()/call getHeight", """
                return this.height; // Paper - getblock optimisations - cache world height/sections
            }

            // Paper start - getblock optimisations - cache world height/sections
            @Override
            public int getMaxY() {
                return this.maxY;
            }

            @Override
            public int getSectionsCount() {
                return this.sectionsCount;
            }

            @Override
            public int getMinSectionY() {
                return this.minSectionY;
            }

            @Override
            public int getMaxSectionY() {
                return this.maxSectionY;
            }

            @Override
            public boolean isInsideBuildHeight(final int blockY) {
                return blockY >= this.minY && blockY <= this.maxY;
            }

            @Override
            public boolean isOutsideBuildHeight(final BlockPos pos) {
                return this.isOutsideBuildHeight(pos.getY());
            }

            @Override
            public boolean isOutsideBuildHeight(final int blockY) {
                return blockY < this.minY || blockY > this.maxY;
            }

            @Override
            public int getSectionIndex(final int blockY) {
                return (blockY >> 4) - this.minSectionY;
            }

            @Override
            public int getSectionIndexFromSectionY(final int sectionY) {
                return sectionY - this.minSectionY;
        """);
        source.insert("before ChunkAccess/carverBiome(Supplier<BiomeGenerationSettings>)", """
            @Override
            public int getSectionYFromSectionIndex(final int sectionIdx) {
                return sectionIdx + this.minSectionY;
            }
            // Paper end - getblock optimisations - cache world height/sections

        """);
        if (source.version().equals("26.3")) {
            source.insert("before ChunkAccess/getNoiseBiome(int, int, int)/try", """
                    // Paper start - get block chunk optimisation
                    int sectionY = (quartY >> QuartPos.BITS) - this.minSection;
                    int rel = quartY & QuartPos.MASK;

                    final LevelChunkSection[] sections = this.sections;

                    if (sectionY < 0) {
                        sectionY = 0;
                        rel = 0;
                    } else if (sectionY >= sections.length) {
                        sectionY = sections.length - 1;
                        rel = QuartPos.MASK;
                    }

                    return sections[sectionY].getNoiseBiome(quartX & QuartPos.MASK, rel, quartZ & QuartPos.MASK);
                    // Paper end - get block chunk optimisation
                }

                // CraftBukkit start
                public void setNoiseBiome(int quartX, int quartY, int quartZ, Holder<Biome> biome) {
            """);
            source.replace("before ChunkAccess/getNoiseBiome(int, int, int)/call getNoiseBiome", "after ChunkAccess/getNoiseBiome(int, int, int)/call addCategory", """
                        this.sections[sectionIndex].setNoiseBiome(quartX & 3, clampedQuartY & 3, quartZ & 3, biome);
                    } catch (Throwable throwable) {
                        CrashReport report = CrashReport.forThrowable(throwable, "Setting biome");
                        CrashReportCategory category = report.addCategory("Biome being set");
            """);
            source.insert("after ChunkAccess/getNoiseBiome(int, int, int)", "    // CraftBukkit end\n");
        } else {
            source.insert("before ChunkAccess/getBiome(int, int, int)/try", """
                    // Paper start - get block chunk optimisation
                    int sectionY = (y >> 4) - this.minSection;
                    int rel = y & 15;

                    final LevelChunkSection[] sections = this.sections;

                    if (sectionY < 0) {
                        sectionY = 0;
                        rel = 0;
                    } else if (sectionY >= sections.length) {
                        sectionY = sections.length - 1;
                        rel = 15;
                    }

                    return sections[sectionY].getBiome(x & 15, rel, z & 15);
                    // Paper end - get block chunk optimisation
                }

                // CraftBukkit start
                public void setBiome(final int x, final int y, final int z, final Holder<Biome> biome) {
            """);
            source.replace("ChunkAccess/getBiome(int, int, int)/call getBiome", """
                        this.sections[sectionIndex].setBiome(SectionPos.sectionRelative(x), SectionPos.sectionRelative(clampedY), SectionPos.sectionRelative(z), biome);
            """);
            source.replace("before ChunkAccess/getBiome(int, int, int)/call forThrowable", "after ChunkAccess/getBiome(int, int, int)/call addCategory", """
                        CrashReport report = CrashReport.forThrowable(t, "Setting biome");
                        CrashReportCategory category = report.addCategory("Biome being set");
            """);
            source.insert("after ChunkAccess/getBiome(int, int, int)", "    // CraftBukkit end\n");
        }
        source.replace("ChunkAccess/initializeLightSources()/call fillFrom", "        // Paper - rewrite chunk system\n");
        source.replace("ChunkAccess/getSkyLightSources()/use this", "        return null; // Paper - rewrite chunk system\n");
    }
}
