package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SerializableChunkData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SerializableChunkData/structureData", """
            , @Nullable net.minecraft.nbt.Tag persistentDataContainer // CraftBukkit - persistentDataContainer
        """);
        source.replace("SerializableChunkData/use Block", """
                Block.BLOCK_STATE_REGISTRY, BlockState.CODEC, PalettedContainer.Strategy.SECTION_STATES, Blocks.AIR.defaultBlockState(), null // Paper - Anti-Xray
        """);
        source.insert("before SerializableChunkData/parse(LevelHeightAccessor, RegistryAccess, CompoundTag)", """
            // Paper start - guard against serializing mismatching coordinates
            // TODO Note: This needs to be re-checked each update
            public static ChunkPos getChunkCoordinate(final CompoundTag chunkData) {
                final int dataVersion = ChunkStorage.getVersion(chunkData);
                if (dataVersion < 2842) { // Level tag is removed after this version
                    final CompoundTag levelData = chunkData.getCompound("Level");
                    return new ChunkPos(levelData.getInt("xPos"), levelData.getInt("zPos"));
                } else {
                    return new ChunkPos(chunkData.getInt("xPos"), chunkData.getInt("zPos"));
                }
            }
            // Paper end - guard against serializing mismatching coordinates
            // Paper start - Attempt to recalculate regionfile header if it is corrupt
            // TODO: Check on update
            public static long getLastWorldSaveTime(final CompoundTag chunkData) {
                final int dataVersion = ChunkStorage.getVersion(chunkData);
                if (dataVersion < 2842) { // Level tag is removed after this version
                    final CompoundTag levelData = chunkData.getCompound("Level");
                    return levelData.getLong("LastUpdate");
                } else {
                    return chunkData.getLong("LastUpdate");
                }
            }
            // Paper end - Attempt to recalculate regionfile header if it is corrupt

            // Paper start - Do not let the server load chunks from newer versions
            private static final int CURRENT_DATA_VERSION = net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion();
            private static final boolean JUST_CORRUPT_IT = Boolean.getBoolean("Paper.ignoreWorldDataVersion");
            // Paper end - Do not let the server load chunks from newer versions

        """);
        source.insert("before SerializableChunkData/parse(LevelHeightAccessor, RegistryAccess, CompoundTag)/logical_complement", """
                net.minecraft.server.level.ServerLevel serverLevel = (net.minecraft.server.level.ServerLevel) levelHeightAccessor; // Paper - Anti-Xray This is is seemingly only called from ChunkMap, where, we have a server level. We'll fight this later if needed.
        """);
        source.replace("SerializableChunkData/parse(LevelHeightAccessor, RegistryAccess, CompoundTag)/chunkPos", """
                    // Paper start - Do not let the server load chunks from newer versions
                    if (tag.contains("DataVersion", net.minecraft.nbt.Tag.TAG_ANY_NUMERIC)) {
                        final int dataVersion = tag.getInt("DataVersion");
                        if (!JUST_CORRUPT_IT && dataVersion > CURRENT_DATA_VERSION) {
                            new RuntimeException("Server attempted to load chunk saved with newer version of minecraft! " + dataVersion + " > " + CURRENT_DATA_VERSION).printStackTrace();
                            System.exit(1);
                        }
                    }
                    // Paper end - Do not let the server load chunks from newer versions
                    ChunkPos chunkPos = new ChunkPos(tag.getInt("xPos"), tag.getInt("zPos")); // Paper - guard against serializing mismatching coordinates; diff on change, see ChunkSerializer#getChunkCoordinate
        """);
        source.replace("SerializableChunkData/parse(LevelHeightAccessor, RegistryAccess, CompoundTag)/_boolean", """
                    boolean _boolean = chunkStatus.isOrAfter(ChunkStatus.LIGHT) && (tag.get("isLightOn") != null && tag.getInt(ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.STARLIGHT_VERSION_TAG) == ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.STARLIGHT_LIGHT_VERSION); // Paper - starlight
        """);
        source.replace("SerializableChunkData/parse(LevelHeightAccessor, RegistryAccess, CompoundTag)/codec", """
                    Codec<PalettedContainer<Holder<Biome>>> codec = makeBiomeCodecRW(registry); // CraftBukkit - read/write
        """);
        source.replace("SerializableChunkData/parse(LevelHeightAccessor, RegistryAccess, CompoundTag)/compound2", """
                        CompoundTag compound2 = list7.getCompound(i2); final CompoundTag sectionData = compound2; // Paper - Anti-Xray - OBFHELPER
        """);
        source.insert("before SerializableChunkData/parse(LevelHeightAccessor, RegistryAccess, CompoundTag)/use BlockState", """
                            // Paper start - Anti-Xray - Add preset block states
                            BlockState[] presetBlockStates = serverLevel.chunkPacketBlockController.getPresetBlockStates(serverLevel, chunkPos, _byte);
        """);
        source.replace("SerializableChunkData/parse(LevelHeightAccessor, RegistryAccess, CompoundTag)/use BLOCK_STATE_CODEC", """
                                Codec<PalettedContainer<BlockState>> blockStateCodec = presetBlockStates == null ? BLOCK_STATE_CODEC : PalettedContainer.codecRW(Block.BLOCK_STATE_REGISTRY, BlockState.CODEC, PalettedContainer.Strategy.SECTION_STATES, Blocks.AIR.defaultBlockState(), presetBlockStates); // Paper - Anti-Xray
                                palettedContainer = blockStateCodec.parse(NbtOps.INSTANCE, sectionData.getCompound("block_states")) // Paper - Anti-Xray
        """);
        source.replace("SerializableChunkData/parse(LevelHeightAccessor, RegistryAccess, CompoundTag)/access AIR", """
                                    Block.BLOCK_STATE_REGISTRY, Blocks.AIR.defaultBlockState(), PalettedContainer.Strategy.SECTION_STATES, presetBlockStates // Paper - Anti-Xray
        """);
        source.replace("SerializableChunkData/parse(LevelHeightAccessor, RegistryAccess, CompoundTag)/palettedContainerRo", """
                            PalettedContainer<Holder<Biome>> palettedContainerRo; // CraftBukkit - read/write
        """);
        source.replace("SerializableChunkData/parse(LevelHeightAccessor, RegistryAccess, CompoundTag)/use Biomes", """
                                    registry.asHolderIdMap(), registry.getOrThrow(Biomes.PLAINS), PalettedContainer.Strategy.SECTION_BIOMES, null // Paper - Anti-Xray - Add preset biomes
        """);
        source.replace("SerializableChunkData/parse(LevelHeightAccessor, RegistryAccess, CompoundTag)/use dataLayer", """
                        // Paper start - starlight
                        SerializableChunkData.SectionData serializableChunkData = new SerializableChunkData.SectionData(_byte, levelChunkSection, dataLayer, dataLayer1);
                        if (sectionData.contains(ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.BLOCKLIGHT_STATE_TAG, net.minecraft.nbt.Tag.TAG_ANY_NUMERIC)) {
                            ((ca.spottedleaf.moonrise.patches.starlight.storage.StarlightSectionData)(Object)serializableChunkData).starlight$setBlockLightState(sectionData.getInt(ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.BLOCKLIGHT_STATE_TAG));
                        }

                        if (sectionData.contains(ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.SKYLIGHT_STATE_TAG, net.minecraft.nbt.Tag.TAG_ANY_NUMERIC)) {
                            ((ca.spottedleaf.moonrise.patches.starlight.storage.StarlightSectionData)(Object)serializableChunkData).starlight$setSkyLightState(sectionData.getInt(ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.SKYLIGHT_STATE_TAG));
                        }
                        list8.add(serializableChunkData);
                        // Paper end - starlight
        """);
        source.insert("after SerializableChunkData/parse(LevelHeightAccessor, RegistryAccess, CompoundTag)/use compound1", """
                        , tag.get("ChunkBukkitValues") // CraftBukkit - ChunkBukkitValues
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
        source.replace("SerializableChunkData/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos)/use poiManager", """
                        //poiManager.checkConsistencyWithBlocks(sectionPos, sectionData.chunkSection); // Paper - rewrite chunk system
        """);
        source.insert("before SerializableChunkData/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos)/access lightCorrect", """
                // CraftBukkit start - load chunk persistent data from nbt - SPIGOT-6814: Already load PDC here to account for 1.17 to 1.18 chunk upgrading.
                if (this.persistentDataContainer instanceof CompoundTag) {
                    chunkAccess.persistentDataContainer.putAll((CompoundTag) this.persistentDataContainer);
                }
                // CraftBukkit end

        """);
        source.replace("SerializableChunkData/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos)/new ImposterProtoChunk", """
                    return this.loadStarlightLightData(level, new ImposterProtoChunk((LevelChunk)chunkAccess, false)); // Paper - starlight
        """);
        source.insert("before SerializableChunkData/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos)/call setBlockEntityNbt", """
                        // Paper start - do not read tile entities positioned outside the chunk
                        final BlockPos blockposition = BlockEntity.getPosFromTag(compoundTag);
                        if ((blockposition.getX() >> 4) != this.chunkPos.x || (blockposition.getZ() >> 4) != this.chunkPos.z) {
                            LOGGER.warn("Tile entity serialized in chunk {} in world '{}' positioned at {} is located outside of the chunk", this.chunkPos, level.getWorld().getName(), blockposition);
                            continue;
                        }
                        // Paper end - do not read tile entities positioned outside the chunk
        """);
        source.replace("SerializableChunkData/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos)/return [2/2]", """
                    return this.loadStarlightLightData(level, protoChunk1); // Paper - starlight
        """);
        source.insert("before SerializableChunkData/copyOf(ServerLevel, ChunkAccess)", """
            // CraftBukkit start - read/write
            private static Codec<PalettedContainer<Holder<Biome>>> makeBiomeCodecRW(Registry<Biome> iregistry) {
                return PalettedContainer.codecRW(iregistry.asHolderIdMap(), iregistry.holderByNameCodec(), PalettedContainer.Strategy.SECTION_BIOMES, iregistry.getOrThrow(Biomes.PLAINS), null); // Paper - Anti-Xray - Add preset biomes
            }
            // CraftBukkit end

        """);
        source.replace("SerializableChunkData/copyOf(ServerLevel, ChunkAccess)/list", """
                    List<SerializableChunkData.SectionData> list = new ArrayList<>(); final List<SerializableChunkData.SectionData> sectionsList = list; // Paper - starlight - OBFHELPER
        """);
        source.replace("before SerializableChunkData/copyOf(ServerLevel, ChunkAccess)/for_loop", "after SerializableChunkData/copyOf(ServerLevel, ChunkAccess)/use levelChunkSection", """
                    // Paper start - starlight
                    final int minLightSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinLightSection(level);
                    final int maxLightSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMaxLightSection(level);
                    final int minBlockSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection(level);

                    final LevelChunkSection[] chunkSections = chunk.getSections();
                    final ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] blockNibbles = ((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)chunk).starlight$getBlockNibbles();
                    final ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] skyNibbles = ((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)chunk).starlight$getSkyNibbles();

                    for (int lightSection = minLightSection; lightSection <= maxLightSection; ++lightSection) {
                        final int lightSectionIdx = lightSection - minLightSection;
                        final int blockSectionIdx = lightSection - minBlockSection;

                        final LevelChunkSection chunkSection = (blockSectionIdx >= 0 && blockSectionIdx < chunkSections.length) ? chunkSections[blockSectionIdx].copy() : null;
                        final ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray.SaveState blockNibble = blockNibbles[lightSectionIdx].getSaveState();
                        final ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray.SaveState skyNibble = skyNibbles[lightSectionIdx].getSaveState();

                        if (chunkSection == null && blockNibble == null && skyNibble == null) {
                            continue;
                        }

                        final SerializableChunkData.SectionData sectionData = new SerializableChunkData.SectionData(
                            lightSection, chunkSection,
                            blockNibble == null ? null : (blockNibble.data == null ? null : new DataLayer(blockNibble.data)),
                            skyNibble == null ? null : (skyNibble.data == null ? null : new DataLayer(skyNibble.data))
                        );

                        if (blockNibble != null) {
                            ((ca.spottedleaf.moonrise.patches.starlight.storage.StarlightSectionData)(Object)sectionData).starlight$setBlockLightState(blockNibble.state);
                        }

                        if (skyNibble != null) {
                            ((ca.spottedleaf.moonrise.patches.starlight.storage.StarlightSectionData)(Object)sectionData).starlight$setSkyLightState(skyNibble.state);
        """);
        source.insert("tail SerializableChunkData/copyOf(ServerLevel, ChunkAccess)/block [4/11]", """

                        sectionsList.add(sectionData);
        """);
        source.insert("after SerializableChunkData/copyOf(ServerLevel, ChunkAccess)/for_loop", """
                    // Paper end - starlight
        """);
        source.insert("before SerializableChunkData/copyOf(ServerLevel, ChunkAccess)/return", """
                    // CraftBukkit start - store chunk persistent data in nbt
                    CompoundTag persistentDataContainer = null;
                    if (!chunk.persistentDataContainer.isEmpty()) { // SPIGOT-6814: Always save PDC to account for 1.17 to 1.18 chunk upgrading.
                        persistentDataContainer = chunk.persistentDataContainer.toTagCompound();
                    }
                    // CraftBukkit end
        """);
        source.insert("after SerializableChunkData/copyOf(ServerLevel, ChunkAccess)/use compoundTag", """
                        , persistentDataContainer // CraftBukkit - persistentDataContainer
        """);
        source.replace("SerializableChunkData/write()/access lastUpdateTime", """
                compoundTag.putLong("LastUpdate", this.lastUpdateTime); // Paper - Diff on change
        """);
        source.replace("SerializableChunkData/write()/compoundTag1", """
                    CompoundTag compoundTag1 = new CompoundTag(); final CompoundTag sectionNBT = compoundTag1; // Paper - starlight - OBFHELPER
        """);
        source.insert("before SerializableChunkData/write()/if [7/10]", """
                    // Paper start - starlight
                    final int blockState = ((ca.spottedleaf.moonrise.patches.starlight.storage.StarlightSectionData)(Object)sectionData).starlight$getBlockLightState();
                    final int skyState = ((ca.spottedleaf.moonrise.patches.starlight.storage.StarlightSectionData)(Object)sectionData).starlight$getSkyLightState();

                    if (blockState > 0) {
                        sectionNBT.putInt(ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.BLOCKLIGHT_STATE_TAG, blockState);
                    }

                    if (skyState > 0) {
                        sectionNBT.putInt(ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.SKYLIGHT_STATE_TAG, skyState);
                    }
                    // Paper end - starlight

        """);
        source.insert("before SerializableChunkData/write()/return", """
                // CraftBukkit start - store chunk persistent data in nbt
                if (this.persistentDataContainer != null) { // SPIGOT-6814: Always save PDC to account for 1.17 to 1.18 chunk upgrading.
                    compoundTag.put("ChunkBukkitValues", this.persistentDataContainer);
                }
                // CraftBukkit end
                // Paper start - starlight
                if (this.lightCorrect && !this.chunkStatus.isBefore(net.minecraft.world.level.chunk.status.ChunkStatus.LIGHT)) {
                    // clobber vanilla value to force vanilla to relight
                    compoundTag.putBoolean("isLightOn", false);
                    // store our light version
                    compoundTag.putInt(ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.STARLIGHT_VERSION_TAG, ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.STARLIGHT_LIGHT_VERSION);
                }
                // Paper end - starlight
        """);
        source.insert("before SerializableChunkData/postLoadChunk(ServerLevel, List<CompoundTag>, List<CompoundTag>)/blockEntity", """
                            // Paper start - do not read tile entities positioned outside the chunk
                            ChunkPos chunkPos = chunk.getPos();
                            if ((posFromTag.getX() >> 4) != chunkPos.x || (posFromTag.getZ() >> 4) != chunkPos.z) {
                                LOGGER.warn("Tile entity serialized in chunk " + chunkPos + " in world '" + level.getWorld().getName() + "' positioned at " + posFromTag + " is located outside of the chunk");
                                continue;
                            }
                            // Paper end - do not read tile entities positioned outside the chunk
        """);
        source.insert("before SerializableChunkData/unpackStructureStart(StructurePieceSerializationContext, CompoundTag, long)/call put", """
                            // CraftBukkit start - load persistent data for structure start
                            net.minecraft.nbt.Tag persistentBase = compound.getCompound(string).get("StructureBukkitValues");
                            if (persistentBase instanceof CompoundTag) {
                                structureStart.persistentDataContainer.putAll((CompoundTag) persistentBase);
                            }
                            // CraftBukkit end
        """);
        source.replace("before SerializableChunkData/SectionData", "tail SerializableChunkData/SectionData", """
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
