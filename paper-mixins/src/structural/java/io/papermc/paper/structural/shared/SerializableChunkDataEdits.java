package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class SerializableChunkDataEdits {

    private SerializableChunkDataEdits() {
    }

    public static void readSectionLight(final Source source) {
        source.insert("before SerializableChunkData/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos)", """
            // Paper start - starlight
            private ProtoChunk loadStarlightLightData(final ServerLevel world, final ProtoChunk ret) {

                final boolean hasSkyLight = world.dimensionType().hasSkyLight();
                final int minSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinLightSection(world);

                final ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] blockNibbles = ca.spottedleaf.moonrise.patches.starlight.light.StarLightEngine.getFilledEmptyLight(world);
                final ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] skyNibbles = ca.spottedleaf.moonrise.patches.starlight.light.StarLightEngine.getFilledEmptyLight(world);

                if (!this.lightCorrect) {
                    ((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)ret).starlight$setBlockNibbles(blockNibbles);
                    ((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)ret).starlight$setSkyNibbles(skyNibbles);
                    return ret;
                }

                try {
                    for (final SerializableChunkData.SectionData sectionData : this.sectionData) {
                        final int y = sectionData.y();
                        final DataLayer blockLight = sectionData.blockLight();
                        final DataLayer skyLight = sectionData.skyLight();

                        final int blockState = ((ca.spottedleaf.moonrise.patches.starlight.storage.StarlightSectionData)(Object)sectionData).starlight$getBlockLightState();
                        final int skyState = ((ca.spottedleaf.moonrise.patches.starlight.storage.StarlightSectionData)(Object)sectionData).starlight$getSkyLightState();

                        if (blockState >= 0) {
                            if (blockLight != null) {
                                blockNibbles[y - minSection] = new ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray(ca.spottedleaf.moonrise.common.util.MixinWorkarounds.clone(blockLight.getData()), blockState); // clone for data safety
                            } else {
                                blockNibbles[y - minSection] = new ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray(null, blockState);
                            }
                        }

                        if (skyState >= 0 && hasSkyLight) {
                            if (skyLight != null) {
                                skyNibbles[y - minSection] = new ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray(ca.spottedleaf.moonrise.common.util.MixinWorkarounds.clone(skyLight.getData()), skyState); // clone for data safety
                            } else {
                                skyNibbles[y - minSection] = new ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray(null, skyState);
                            }
                        }
                    }

                    ((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)ret).starlight$setBlockNibbles(blockNibbles);
                    ((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)ret).starlight$setSkyNibbles(skyNibbles);
                } catch (final Throwable thr) {
                    ret.setLightCorrect(false);

                    LOGGER.error("Failed to parse light data for chunk " + ret.getPos() + " in world '" + ca.spottedleaf.moonrise.common.util.WorldUtil.getWorldName(world) + "'", thr);
                }

                return ret;
            }
            // Paper end - starlight

        """);
    }

    public static void storeSectionLight(final Source source, final String start, final String end) {
        source.replace(start, end, """
            // Paper start - starlight - convert from record
            public static final class SectionData implements ca.spottedleaf.moonrise.patches.starlight.storage.StarlightSectionData { // Paper - starlight - our diff
                private final int y;
                @javax.annotation.Nullable
                private final net.minecraft.world.level.chunk.LevelChunkSection chunkSection;
                @javax.annotation.Nullable
                private final net.minecraft.world.level.chunk.DataLayer blockLight;
                @javax.annotation.Nullable
                private final net.minecraft.world.level.chunk.DataLayer skyLight;

                // Paper start - starlight - our diff
                private int blockLightState = -1;
                private int skyLightState = -1;

                @Override
                public final int starlight$getBlockLightState() {
                    return this.blockLightState;
                }

                @Override
                public final void starlight$setBlockLightState(final int state) {
                    this.blockLightState = state;
                }

                @Override
                public final int starlight$getSkyLightState() {
                    return this.skyLightState;
                }

                @Override
                public final void starlight$setSkyLightState(final int state) {
                    this.skyLightState = state;
                }
                // Paper end - starlight - our diff

                public SectionData(int y, @javax.annotation.Nullable net.minecraft.world.level.chunk.LevelChunkSection chunkSection, @javax.annotation.Nullable net.minecraft.world.level.chunk.DataLayer blockLight, @javax.annotation.Nullable net.minecraft.world.level.chunk.DataLayer skyLight) {
                    this.y = y;
                    this.chunkSection = chunkSection;
                    this.blockLight = blockLight;
                    this.skyLight = skyLight;
                }

                public int y() {
                    return y;
                }

                @javax.annotation.Nullable
                public net.minecraft.world.level.chunk.LevelChunkSection chunkSection() {
                    return chunkSection;
                }

                @javax.annotation.Nullable
                public net.minecraft.world.level.chunk.DataLayer blockLight() {
                    return blockLight;
                }

                @javax.annotation.Nullable
                public net.minecraft.world.level.chunk.DataLayer skyLight() {
                    return skyLight;
                }
                // Paper end - starlight - convert from record
        """);
    }
}
