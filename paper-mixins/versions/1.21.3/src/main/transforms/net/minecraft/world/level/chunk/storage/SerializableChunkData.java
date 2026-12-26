package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SerializableChunkData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SerializableChunkData/use Block", """
            public static final Codec<PalettedContainer<BlockState>> BLOCK_STATE_CODEC = PalettedContainer.codecRW(Block.BLOCK_STATE_REGISTRY, BlockState.CODEC, PalettedContainer.Strategy.SECTION_STATES, Blocks.AIR.defaultBlockState(), null); // Paper start - Anti-Xray
        """);
        source.insert("after SerializableChunkData/SKY_LIGHT_TAG", """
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
                net.minecraft.server.level.ServerLevel serverLevel = (net.minecraft.server.level.ServerLevel) world; // Paper - Anti-Xray This is is seemingly only called from ChunkMap, where, we have a server level. We'll fight this later if needed.
        """);
        source.replace("SerializableChunkData/parse(LevelHeightAccessor, RegistryAccess, CompoundTag)/call getInt", """
                    // Paper start - Do not let the server load chunks from newer versions
                    if (nbt.contains("DataVersion", net.minecraft.nbt.Tag.TAG_ANY_NUMERIC)) {
                        final int dataVersion = nbt.getInt("DataVersion");
                        if (!JUST_CORRUPT_IT && dataVersion > CURRENT_DATA_VERSION) {
                            new RuntimeException("Server attempted to load chunk saved with newer version of minecraft! " + dataVersion + " > " + CURRENT_DATA_VERSION).printStackTrace();
                            System.exit(1);
                        }
                    }
                    // Paper end - Do not let the server load chunks from newer versions
                    ChunkPos chunkcoordintpair = new ChunkPos(nbt.getInt("xPos"), nbt.getInt("zPos")); // Paper - guard against serializing mismatching coordinates; diff on change, see ChunkSerializer#getChunkCoordinate
        """);
        source.replace("SerializableChunkData/parse(LevelHeightAccessor, RegistryAccess, CompoundTag)/flag", """
                    boolean flag = chunkstatus.isOrAfter(ChunkStatus.LIGHT) && (nbt.get("isLightOn") != null && nbt.getInt(ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.STARLIGHT_VERSION_TAG) == ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.STARLIGHT_LIGHT_VERSION); // Paper - starlight
        """);
        source.replace("SerializableChunkData/parse(LevelHeightAccessor, RegistryAccess, CompoundTag)/nbttagcompound3", """
                        CompoundTag nbttagcompound3 = nbttaglist2.getCompound(i1); final CompoundTag sectionData = nbttagcompound3; // Paper - Anti-Xray - OBFHELPER
        """);
        source.insert("after SerializableChunkData/parse(LevelHeightAccessor, RegistryAccess, CompoundTag)/datapaletteblock", """
                            // Paper start - Anti-Xray - Add preset block states
                            BlockState[] presetBlockStates = serverLevel.chunkPacketBlockController.getPresetBlockStates(serverLevel, chunkcoordintpair, b0);

        """);
        source.replace("SerializableChunkData/parse(LevelHeightAccessor, RegistryAccess, CompoundTag)/access BLOCK_STATE_CODEC", """
                                Codec<PalettedContainer<BlockState>> blockStateCodec = presetBlockStates == null ? BLOCK_STATE_CODEC : PalettedContainer.codecRW(Block.BLOCK_STATE_REGISTRY, BlockState.CODEC, PalettedContainer.Strategy.SECTION_STATES, Blocks.AIR.defaultBlockState(), presetBlockStates); // Paper - Anti-Xray
                                datapaletteblock = blockStateCodec.parse(NbtOps.INSTANCE, sectionData.getCompound("block_states")).promotePartial((s1) -> { // Paper - Anti-Xray
        """);
        source.replace("SerializableChunkData/parse(LevelHeightAccessor, RegistryAccess, CompoundTag)/access AIR", """
                                datapaletteblock = new PalettedContainer<>(Block.BLOCK_STATE_REGISTRY, Blocks.AIR.defaultBlockState(), PalettedContainer.Strategy.SECTION_STATES, presetBlockStates); // Paper - Anti-Xray
        """);
        source.replace("SerializableChunkData/parse(LevelHeightAccessor, RegistryAccess, CompoundTag)/use Biomes", """
                                object = new PalettedContainer<>(iregistry.asHolderIdMap(), iregistry.getOrThrow(Biomes.PLAINS), PalettedContainer.Strategy.SECTION_BIOMES, null);  // Paper - Anti-Xray - Add preset biomes
        """);
        source.replace("SerializableChunkData/parse(LevelHeightAccessor, RegistryAccess, CompoundTag)/use nibblearray", """
                        // Paper start - starlight
                        SerializableChunkData.SectionData serializableChunkData = new SerializableChunkData.SectionData(b0, chunksection, nibblearray, nibblearray1);
                        if (sectionData.contains(ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.BLOCKLIGHT_STATE_TAG, Tag.TAG_ANY_NUMERIC)) {
                            ((ca.spottedleaf.moonrise.patches.starlight.storage.StarlightSectionData)(Object)serializableChunkData).starlight$setBlockLightState(sectionData.getInt(ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.BLOCKLIGHT_STATE_TAG));
                        }

                        if (sectionData.contains(ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.SKYLIGHT_STATE_TAG, Tag.TAG_ANY_NUMERIC)) {
                            ((ca.spottedleaf.moonrise.patches.starlight.storage.StarlightSectionData)(Object)serializableChunkData).starlight$setSkyLightState(sectionData.getInt(ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.SKYLIGHT_STATE_TAG));
                        }
                        list4.add(serializableChunkData);
                        // Paper end - starlight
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
        source.replace("SerializableChunkData/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos)/use poiStorage", """
                        //poiStorage.checkConsistencyWithBlocks(sectionposition, serializablechunkdata_b.chunkSection); // Paper - rewrite chunk system
        """);
        source.replace("SerializableChunkData/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos)/new ImposterProtoChunk", """
                    return this.loadStarlightLightData(world, new ImposterProtoChunk((LevelChunk) object, false)); // Paper - starlight
        """);
        source.insert("before SerializableChunkData/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos)/call setBlockEntityNbt", """
                        // Paper start - do not read tile entities positioned outside the chunk
                        final BlockPos blockposition = BlockEntity.getPosFromTag(nbttagcompound);
                        if ((blockposition.getX() >> 4) != chunkPos.x || (blockposition.getZ() >> 4) != chunkPos.z) {
                            LOGGER.warn("Tile entity serialized in chunk {} in world '{}' positioned at {} is located outside of the chunk", chunkPos, world.getWorld().getName(), blockposition);
                            continue;
                        }
                        // Paper end - do not read tile entities positioned outside the chunk
        """);
        source.replace("SerializableChunkData/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos)/return [2/2]", """
                    return this.loadStarlightLightData(world, protochunk1); // Paper - starlight
        """);
        source.replace("head SerializableChunkData/makeBiomeCodecRW(Registry<Biome>)", "tail SerializableChunkData/makeBiomeCodecRW(Registry<Biome>)", """
                return PalettedContainer.codecRW(iregistry.asHolderIdMap(), iregistry.holderByNameCodec(), PalettedContainer.Strategy.SECTION_BIOMES, iregistry.getOrThrow(Biomes.PLAINS), null); // Paper - Anti-Xray - Add preset biomes
        """);
        source.replace("SerializableChunkData/copyOf(ServerLevel, ChunkAccess)/list", """
                    List<SerializableChunkData.SectionData> list = new ArrayList(); final List<SerializableChunkData.SectionData> sections = list; // Paper - starlight - OBFHELPER
        """);
        source.replace("before SerializableChunkData/copyOf(ServerLevel, ChunkAccess)/i", "after SerializableChunkData/copyOf(ServerLevel, ChunkAccess)/nibblearray3", """
                    // Paper start - starlight
                    final int minLightSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinLightSection(world);
                    final int maxLightSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMaxLightSection(world);
                    final int minBlockSection = ca.spottedleaf.moonrise.common.util.WorldUtil.getMinSection(world);

                    final LevelChunkSection[] chunkSections = chunk.getSections();
                    final ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] blockNibbles = ((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)chunk).starlight$getBlockNibbles();
                    final ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray[] skyNibbles = ((ca.spottedleaf.moonrise.patches.starlight.chunk.StarlightChunk)chunk).starlight$getSkyNibbles();

                    for (int lightSection = minLightSection; lightSection <= maxLightSection; ++lightSection) {
                        final int lightSectionIdx = lightSection - minLightSection;
                        final int blockSectionIdx = lightSection - minBlockSection;
        """);
        source.replace("before SerializableChunkData/copyOf(ServerLevel, ChunkAccess)/conditional_or", "after SerializableChunkData/copyOf(ServerLevel, ChunkAccess)/array_access", """
                        final LevelChunkSection chunkSection = (blockSectionIdx >= 0 && blockSectionIdx < chunkSections.length) ? chunkSections[blockSectionIdx].copy() : null;
                        final ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray.SaveState blockNibble = blockNibbles[lightSectionIdx].getSaveState();
                        final ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray.SaveState skyNibble = skyNibbles[lightSectionIdx].getSaveState();
        """);
        source.replace("SerializableChunkData/copyOf(ServerLevel, ChunkAccess)/use chunksection", """
                        if (chunkSection == null && blockNibble == null && skyNibble == null) {
                            continue;
        """);
        source.insert("tail SerializableChunkData/copyOf(ServerLevel, ChunkAccess)/block [4/14]", """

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
                        }

                        sections.add(sectionData);
        """);
        source.insert("after SerializableChunkData/copyOf(ServerLevel, ChunkAccess)/for_loop", """
                    // Paper end - starlight
        """);
        source.replace("SerializableChunkData/write()/access lastUpdateTime", """
                nbttagcompound.putLong("LastUpdate", this.lastUpdateTime); // Paper - Diff on change
        """);
        source.replace("before SerializableChunkData/write()/call next", "after SerializableChunkData/write()/nbttagcompound1", """
                    SerializableChunkData.SectionData serializablechunkdata_b = (SerializableChunkData.SectionData) iterator.next(); final SerializableChunkData.SectionData sectionData = serializablechunkdata_b; // Paper - starlight - OBFHELPER
                    CompoundTag nbttagcompound1 = new CompoundTag(); final CompoundTag sectionNBT = nbttagcompound1; // Paper - starlight - OBFHELPER
        """);
        source.insert("before SerializableChunkData/write()/if [7/11]", """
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
                // Paper start - starlight
                if (this.lightCorrect && !this.chunkStatus.isBefore(net.minecraft.world.level.chunk.status.ChunkStatus.LIGHT)) {
                    // clobber vanilla value to force vanilla to relight
                    nbttagcompound.putBoolean("isLightOn", false);
                    // store our light version
                    nbttagcompound.putInt(ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.STARLIGHT_VERSION_TAG, ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.STARLIGHT_LIGHT_VERSION);
                }
                // Paper end - starlight
        """);
        source.replace("after SerializableChunkData/postLoadChunk(ServerLevel, List<CompoundTag>, List<CompoundTag>)/chunk", "before SerializableChunkData/postLoadChunk(ServerLevel, List<CompoundTag>, List<CompoundTag>)/logical_complement", "");
        source.replace("SerializableChunkData/postLoadChunk(ServerLevel, List<CompoundTag>, List<CompoundTag>)/use world [3/6]", "");
        source.replace("before SerializableChunkData/postLoadChunk(ServerLevel, List<CompoundTag>, List<CompoundTag>)/use world [4/6]", "before SerializableChunkData/postLoadChunk(ServerLevel, List<CompoundTag>, List<CompoundTag>)/while_loop", "");
        source.insert("before SerializableChunkData/postLoadChunk(ServerLevel, List<CompoundTag>, List<CompoundTag>)/tileentity", """
                            // Paper start - do not read tile entities positioned outside the chunk
                            ChunkPos chunkPos = chunk.getPos();
                            if ((blockposition.getX() >> 4) != chunkPos.x || (blockposition.getZ() >> 4) != chunkPos.z) {
                                LOGGER.warn("Tile entity serialized in chunk " + chunkPos + " in world '" + world.getWorld().getName() + "' positioned at " + blockposition + " is located outside of the chunk");
                                continue;
                            }
                            // Paper end - do not read tile entities positioned outside the chunk
        """);
        source.replace("after SerializableChunkData/postLoadChunk(ServerLevel, List<CompoundTag>, List<CompoundTag>)/while_loop", "after SerializableChunkData/postLoadChunk(ServerLevel, List<CompoundTag>, List<CompoundTag>)/use world [6/6]", "");
        source.replace("before SerializableChunkData/SectionData", "after SerializableChunkData/SectionData/y", """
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
