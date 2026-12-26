package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SerializableChunkData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SerializableChunkData/structureData", """
            , net.minecraft.nbt.@Nullable Tag persistentDataContainer // CraftBukkit - persistentDataContainer
        """);
        source.insert("before SerializableChunkData/parse(LevelHeightAccessor, PalettedContainerFactory, CompoundTag)", """
            // Paper start - guard against serializing mismatching coordinates
            // TODO Note: This needs to be re-checked each update
            public static ChunkPos getChunkCoordinate(final CompoundTag chunkData) {
                final int dataVersion = NbtUtils.getDataVersion(chunkData);
                if (dataVersion < 2842) { // Level tag is removed after this version
                    final CompoundTag levelData = chunkData.getCompoundOrEmpty("Level");
                    return new ChunkPos(levelData.getIntOr("xPos", 0), levelData.getIntOr("zPos", 0));
                } else {
                    return new ChunkPos(chunkData.getIntOr("xPos", 0), chunkData.getIntOr("zPos", 0));
                }
            }
            // Paper end - guard against serializing mismatching coordinates

            // Paper start - Do not let the server load chunks from newer versions
            private static final int CURRENT_DATA_VERSION = net.minecraft.SharedConstants.getCurrentVersion().dataVersion().version();
            private static final boolean JUST_CORRUPT_IT = Boolean.getBoolean("Paper.ignoreWorldDataVersion");
            // Paper end - Do not let the server load chunks from newer versions

        """);
        source.insert("before SerializableChunkData/parse(LevelHeightAccessor, PalettedContainerFactory, CompoundTag)/call getString", """
                net.minecraft.server.level.ServerLevel serverLevel = (net.minecraft.server.level.ServerLevel) levelHeight; // Paper - Anti-Xray This is is seemingly only called from ChunkMap, where, we have a server level. We'll fight this later if needed.
        """);
        source.replace("SerializableChunkData/parse(LevelHeightAccessor, PalettedContainerFactory, CompoundTag)/call getIntOr", """
                // Paper start - Do not let the server load chunks from newer versions
                chunkData.getInt("DataVersion").ifPresent(dataVersion -> {
                    if (!JUST_CORRUPT_IT && dataVersion > CURRENT_DATA_VERSION) {
                        new RuntimeException("Server attempted to load chunk saved with newer version of minecraft! " + dataVersion + " > " + CURRENT_DATA_VERSION).printStackTrace();
                        System.exit(1);
                    }
                });
                // Paper end - Do not let the server load chunks from newer versions
                ChunkPos chunkPos = new ChunkPos(chunkData.getIntOr("xPos", 0), chunkData.getIntOr("zPos", 0)); // Paper - guard against serializing mismatching coordinates; diff on change, see ChunkSerializer#getChunkCoordinate
        """);
        source.replace("SerializableChunkData/parse(LevelHeightAccessor, PalettedContainerFactory, CompoundTag)/call getBooleanOr", """
                boolean lightCorrect = status.isOrAfter(ChunkStatus.LIGHT) && (chunkData.get("isLightOn") != null && chunkData.getIntOr(ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.STARLIGHT_VERSION_TAG, -1) == ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.STARLIGHT_LIGHT_VERSION); // Paper - starlight
        """);
        source.replace("SerializableChunkData/parse(LevelHeightAccessor, PalettedContainerFactory, CompoundTag)/call biomeContainerCodec", """
                Codec<PalettedContainer<Holder<Biome>>> biomesCodec = containerFactory.biomeContainerRWCodec(); // CraftBukkit - read/write
        """);
        source.insert("before SerializableChunkData/parse(LevelHeightAccessor, PalettedContainerFactory, CompoundTag)/blocks", """
                            final BlockState[] presetBlockStates = serverLevel.chunkPacketBlockController.getPresetBlockStates(serverLevel, chunkPos, y); // Paper - Anti-Xray - Add preset block states
                            final Codec<PalettedContainer<BlockState>> antiXrayBlockStateCodec = presetBlockStates == null ? blockStatesCodec : PalettedContainer.codecRW(BlockState.CODEC, containerFactory.blockStatesStrategy(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), presetBlockStates); // Paper - Anti-Xray
        """);
        source.replace("SerializableChunkData/parse(LevelHeightAccessor, PalettedContainerFactory, CompoundTag)/use blockStatesCodec", """
                                    container -> antiXrayBlockStateCodec.parse(NbtOps.INSTANCE, container) // Paper - Anti-Xray
        """);
        if (source.version().equals("26.3")) {
            source.replace("SerializableChunkData/parse(LevelHeightAccessor, PalettedContainerFactory, CompoundTag)/call getCompound [5/5]", """
                                PalettedContainer<Holder<Biome>> biomes = sectionTag.getCompound("biomes") // CraftBukkit - read/write
            """);
        } else {
            source.replace("SerializableChunkData/parse(LevelHeightAccessor, PalettedContainerFactory, CompoundTag)/call getCompound [5/6]", """
                                PalettedContainer<Holder<Biome>> biomes = sectionTag.getCompound("biomes") // CraftBukkit - read/write
            """);
        }
        source.replace("SerializableChunkData/parse(LevelHeightAccessor, PalettedContainerFactory, CompoundTag)/new SerializableChunkData.SectionData", """
                        // Paper start - starlight
                        SerializableChunkData.SectionData serializableChunkData = new SerializableChunkData.SectionData(y, section, blockLight, skyLight);
                        if (sectionTag.contains(ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.BLOCKLIGHT_STATE_TAG)) {
                            ((ca.spottedleaf.moonrise.patches.starlight.storage.StarlightSectionData)(Object)serializableChunkData).starlight$setBlockLightState(sectionTag.getIntOr(ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.BLOCKLIGHT_STATE_TAG, 0));
                        }

                        if (sectionTag.contains(ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.SKYLIGHT_STATE_TAG)) {
                            ((ca.spottedleaf.moonrise.patches.starlight.storage.StarlightSectionData)(Object)serializableChunkData).starlight$setSkyLightState(sectionTag.getIntOr(ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.SKYLIGHT_STATE_TAG, 0));
                        }
                        sectionData.add(serializableChunkData);
                        // Paper end - starlight
        """);
        source.insert("after SerializableChunkData/parse(LevelHeightAccessor, PalettedContainerFactory, CompoundTag)/use structureData", """
                    , chunkData.get("ChunkBukkitValues") // CraftBukkit - ChunkBukkitValues
        """);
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
        source.replace("SerializableChunkData/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos)/call checkConsistencyWithBlocks", """
                        //poiManager.checkConsistencyWithBlocks(sectionPos, section.chunkSection); // Paper - rewrite chunk system
        """);
        source.insert("before SerializableChunkData/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos)/call setLightCorrect", """
                // CraftBukkit start - load chunk persistent data from nbt - SPIGOT-6814: Already load PDC here to account for 1.17 to 1.18 chunk upgrading.
                if (this.persistentDataContainer instanceof CompoundTag compoundTag) {
                    chunk.persistentDataContainer.putAll(compoundTag);
                }
                // CraftBukkit end

        """);
        if (source.version().equals("26.3")) {
            source.replace("SerializableChunkData/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos)/new ImposterProtoChunk", """
                        return this.loadStarlightLightData(level, new ImposterProtoChunk((LevelChunk)chunk, false)); // Paper - starlight
            """);
            source.replace("SerializableChunkData/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos)/use protoChunk [7/7]", """
                    return this.loadStarlightLightData(level, protoChunk); // Paper - starlight
            """);
        } else {
            source.replace("SerializableChunkData/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos)/new ImposterProtoChunk", """
                        return this.loadStarlightLightData(level, new ImposterProtoChunk((LevelChunk)chunk)); // Paper - starlight
            """);
            source.replace("SerializableChunkData/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos)/use protoChunk [8/8]", """
                    return this.loadStarlightLightData(level, protoChunk); // Paper - starlight
            """);
        }
        source.replace("before SerializableChunkData/copyOf(ServerLevel, ChunkAccess)/call getSections", "after SerializableChunkData/copyOf(ServerLevel, ChunkAccess)/new SerializableChunkData.SectionData", """
                // Paper start - starlight
                final int minLightSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinLightSection(level);
                final int maxLightSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMaxLightSection(level);
                final int minBlockSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection(level);

                final boolean copy = !ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder.DO_NOT_COPY_SAVED_DATA.get().booleanValue();

                final LevelChunkSection[] chunkSections = chunk.getSections();
                final ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] blockNibbles = ((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)chunk).starlight$getBlockNibbles();
                final ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] skyNibbles = ((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)chunk).starlight$getSkyNibbles();

                for (int lightSection = minLightSection; lightSection <= maxLightSection; ++lightSection) {
                    final int lightSectionIdx = lightSection - minLightSection;
                    final int blockSectionIdx = lightSection - minBlockSection;

                    final LevelChunkSection chunkSection = (blockSectionIdx >= 0 && blockSectionIdx < chunkSections.length) ? (copy ? chunkSections[blockSectionIdx].copy() : chunkSections[blockSectionIdx]) : null;
                    final ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray.SaveState blockNibble = blockNibbles[lightSectionIdx].getSaveState();
                    final ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray.SaveState skyNibble = skyNibbles[lightSectionIdx].getSaveState();

                    if (chunkSection == null && blockNibble == null && skyNibble == null) {
                        continue;
                    }

                    final SerializableChunkData.SectionData section = new SerializableChunkData.SectionData(
                        lightSection, chunkSection,
                        blockNibble == null ? null : (blockNibble.data == null ? null : new DataLayer(blockNibble.data)),
                        skyNibble == null ? null : (skyNibble.data == null ? null : new DataLayer(skyNibble.data))
                    );

                    if (blockNibble != null) {
                        ((ca.spottedleaf.moonrise.patches.starlight.storage.StarlightSectionData)(Object)section).starlight$setBlockLightState(blockNibble.state);
        """);
        source.insert("after SerializableChunkData/copyOf(ServerLevel, ChunkAccess)/if [2/4]", """

                    if (skyNibble != null) {
                        ((ca.spottedleaf.moonrise.patches.starlight.storage.StarlightSectionData)(Object)section).starlight$setSkyLightState(skyNibble.state);
                    }

                    sectionData.add(section);
        """);
        source.insert("after SerializableChunkData/copyOf(ServerLevel, ChunkAccess)/for_loop", "        // Paper end - starlight\n");
        source.insert("before SerializableChunkData/copyOf(ServerLevel, ChunkAccess)/new SerializableChunkData", """
                // CraftBukkit start - store chunk persistent data in nbt
                CompoundTag persistentDataContainer = null;
                if (!chunk.persistentDataContainer.isEmpty()) { // SPIGOT-6814: Always save PDC to account for 1.17 to 1.18 chunk upgrading.
                    persistentDataContainer = chunk.persistentDataContainer.toTagCompound();
                }
                // CraftBukkit end
        """);
        source.insert("after SerializableChunkData/copyOf(ServerLevel, ChunkAccess)/use structureData", """
                    , persistentDataContainer // CraftBukkit - persistentDataContainer
        """);
        source.insert("before SerializableChunkData/write()/call isEmpty [2/2]", """
                    // Paper start - starlight
                    final int blockState = ((ca.spottedleaf.moonrise.patches.starlight.storage.StarlightSectionData)(Object)section).starlight$getBlockLightState();
                    final int skyState = ((ca.spottedleaf.moonrise.patches.starlight.storage.StarlightSectionData)(Object)section).starlight$getSkyLightState();

                    if (blockState > 0) {
                        sectionTag.putInt(ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.BLOCKLIGHT_STATE_TAG, blockState);
                    }

                    if (skyState > 0) {
                        sectionTag.putInt(ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.SKYLIGHT_STATE_TAG, skyState);
                    }
                    // Paper end - starlight

        """);
        source.insert("before SerializableChunkData/write()/return", """
                // CraftBukkit start - store chunk persistent data in nbt
                if (this.persistentDataContainer != null) { // SPIGOT-6814: Always save PDC to account for 1.17 to 1.18 chunk upgrading.
                    tag.put("ChunkBukkitValues", this.persistentDataContainer);
                }
                // CraftBukkit end
                // Paper start - starlight
                if (this.lightCorrect && !this.chunkStatus.isBefore(net.minecraft.world.level.chunk.status.ChunkStatus.LIGHT)) {
                    // clobber vanilla value to force vanilla to relight
                    tag.putBoolean("isLightOn", false);
                    // store our light version
                    tag.putInt(ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.STARLIGHT_VERSION_TAG, ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.STARLIGHT_LIGHT_VERSION);
                }
                // Paper end - starlight
        """);
        source.insert("before SerializableChunkData/unpackStructureStart(StructurePieceSerializationContext, CompoundTag, long)/call put", """
                            // CraftBukkit start - load persistent data for structure start
                            net.minecraft.nbt.Tag persistentBase = startsTag.getCompoundOrEmpty(key).get("StructureBukkitValues");
                            if (persistentBase instanceof CompoundTag compoundTag) {
                                start.persistentDataContainer.putAll(compoundTag);
                            }
                            // CraftBukkit end
        """);
        if (source.version().equals("26.4.1")) {
            source.replace("SerializableChunkData/scanStructures(ChunkStructureScanner, ChunkPos)/call dimension", """
                                        chunkTag, ChunkMap.getChunkDataFixContextTag(scanner.dimension(), scanner.typeNameForDataFixer(), Registries.levelToLevelStem(scanner.dimension())) // Paper - pass level stem
            """);
            source.replace("SerializableChunkData/scanStructures(ChunkStructureScanner, ChunkPos)/call fixerUpper", """
                                    CompoundTag fixedChunkTag = ca.spottedleaf.dataconverter.minecraft.MCDataConverter.convertTag(ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry.CHUNK, DataFixTypes.CHUNK, chunkTag, version, ca.spottedleaf.dataconverter.minecraft.util.Version.getCurrentVersion()); // Paper - replace chunk converter
            """);
            source.replace("SerializableChunkData/scanStructures(ChunkStructureScanner, ChunkPos)/call backgroundExecutor", """
                            scanner.storageAccess() instanceof ca.spottedleaf.moonrise.patches.chunk_system.storage.ChunkMapChunkScanAccess chunkMapScanAccess ? chunkMapScanAccess.loadExecutor() : Util.backgroundExecutor() // Paper - rewrite chunk system - process scanned structure data on the chunk load executor at the scanner's priority
            """);
        }
        source.replace("SerializableChunkData/SectionData/y", """
            // Paper start - starlight - convert from record
            public static final class SectionData implements ca.spottedleaf.moonrise.patches.starlight.storage.StarlightSectionData { // Paper - starlight - our diff
                private final int y;
                private final @Nullable LevelChunkSection chunkSection;
                private final @Nullable DataLayer blockLight;
                private final @Nullable DataLayer skyLight;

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

                public SectionData(int y, @Nullable LevelChunkSection chunkSection, @Nullable DataLayer blockLight, @Nullable DataLayer skyLight) {
                    this.y = y;
                    this.chunkSection = chunkSection;
                    this.blockLight = blockLight;
                    this.skyLight = skyLight;
                }

                public int y() {
                    return this.y;
                }

                public @Nullable LevelChunkSection chunkSection() {
                    return this.chunkSection;
                }

                public @Nullable DataLayer blockLight() {
                    return this.blockLight;
                }

                public @Nullable DataLayer skyLight() {
                    return this.skyLight;
                }
                // Paper end - starlight - convert from record
        """);
    }
}
