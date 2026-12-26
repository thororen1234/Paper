package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkSerializer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head ChunkSerializer", """
            // Paper start
            // TODO: Check on update
            public static long getLastWorldSaveTime(CompoundTag chunkData) {
                final int dataVersion = ChunkStorage.getVersion(chunkData);
                if (dataVersion < 2842) { // Level tag is removed after this version
                    final CompoundTag levelData = chunkData.getCompound("Level");
                    return levelData.getLong("LastUpdate");
                } else {
                    return chunkData.getLong("LastUpdate");
                }
            }
            // Paper end
        """);
        source.replace("before ChunkSerializer/call codec", "before ChunkSerializer/LOGGER", """
            public static final Codec<PalettedContainer<BlockState>> BLOCK_STATE_CODEC = PalettedContainer.codec(Block.BLOCK_STATE_REGISTRY, BlockState.CODEC, PalettedContainer.Strategy.SECTION_STATES, Blocks.AIR.defaultBlockState(), null); // Paper - Anti-Xray - Add preset block states
        """);
        source.insert("tail ChunkSerializer/<init>()", """
            // Paper start - replace light engine impl
            private static final int STARLIGHT_LIGHT_VERSION = 7;

            private static final String BLOCKLIGHT_STATE_TAG = "starlight.blocklight_state";
            private static final String SKYLIGHT_STATE_TAG = "starlight.skylight_state";
            private static final String STARLIGHT_VERSION_TAG = "starlight.light_version";
            // Paper end - replace light engine impl

        """);
        source.insert("before ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)", """
            // Paper start - guard against serializing mismatching coordinates
            // TODO Note: This needs to be re-checked each update
            public static ChunkPos getChunkCoordinate(CompoundTag chunkData) {
                final int dataVersion = ChunkStorage.getVersion(chunkData);
                if (dataVersion < 2842) { // Level tag is removed after this version
                    final CompoundTag levelData = chunkData.getCompound("Level");
                    return new ChunkPos(levelData.getInt("xPos"), levelData.getInt("zPos"));
                } else {
                    return new ChunkPos(chunkData.getInt("xPos"), chunkData.getInt("zPos"));
                }
            }
            // Paper end
            // Paper start
            public static final class InProgressChunkHolder {

                public final ProtoChunk protoChunk;
                public final java.util.ArrayDeque<Runnable> tasks;

                public CompoundTag poiData;

                public InProgressChunkHolder(final ProtoChunk protoChunk, final java.util.ArrayDeque<Runnable> tasks) {
                    this.protoChunk = protoChunk;
                    this.tasks = tasks;
                }
            }
            // Paper end

        """);
        source.replace("head ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)", "after ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/call getInt", """
                // Paper start - add variant for async calls
                InProgressChunkHolder holder = loadChunk(world, poiStorage, chunkPos, nbt, true);
                holder.tasks.forEach(Runnable::run);
                return holder.protoChunk;
            }

            // Paper start
            private static final int CURRENT_DATA_VERSION = SharedConstants.getCurrentVersion().getDataVersion().getVersion();
            private static final boolean JUST_CORRUPT_IT = Boolean.getBoolean("Paper.ignoreWorldDataVersion");
            // Paper end
            public static InProgressChunkHolder loadChunk(ServerLevel world, PoiManager poiStorage, ChunkPos chunkPos, CompoundTag nbt, boolean distinguish) {
                java.util.ArrayDeque<Runnable> tasksToExecuteOnMain = new java.util.ArrayDeque<>();
                // Paper end
                // Paper start - Do NOT attempt to load chunks saved with newer versions
                if (nbt.contains("DataVersion", 99)) {
                    int dataVersion = nbt.getInt("DataVersion");
                    if (!JUST_CORRUPT_IT && dataVersion > CURRENT_DATA_VERSION) {
                        new RuntimeException("Server attempted to load chunk saved with newer version of minecraft! " + dataVersion + " > " + CURRENT_DATA_VERSION).printStackTrace();
                        System.exit(1);
                    }
                }
                // Paper end
                ChunkPos chunkcoordintpair1 = new ChunkPos(nbt.getInt("xPos"), nbt.getInt("zPos")); // Paper - diff on change, see ChunkSerializer#getChunkCoordinate
        """);
        source.replace("ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/flag", """
                boolean flag = getStatus(nbt).isOrAfter(ChunkStatus.LIGHT) && nbt.get("isLightOn") != null && nbt.getInt(STARLIGHT_VERSION_TAG) == STARLIGHT_LIGHT_VERSION; // Paper
        """);
        source.insert("after ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/lightengine", """
                // Paper start
                ca.spottedleaf.starlight.common.light.SWMRNibbleArray[] blockNibbles = ca.spottedleaf.starlight.common.light.StarLightEngine.getFilledEmptyLight(world); // Paper - replace light impl
                ca.spottedleaf.starlight.common.light.SWMRNibbleArray[] skyNibbles = ca.spottedleaf.starlight.common.light.StarLightEngine.getFilledEmptyLight(world); // Paper - replace light impl
                final int minSection = io.papermc.paper.util.WorldUtil.getMinLightSection(world);
                final int maxSection = io.papermc.paper.util.WorldUtil.getMaxLightSection(world);
                boolean canReadSky = world.dimensionType().hasSkyLight();
                // Paper end
        """);
        source.insert("before ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/call retainData", """
                    tasksToExecuteOnMain.add(() -> { // Paper - delay this task since we're executing off-main
        """);
        source.insert("after ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/call retainData", """
                    }); // Paper - delay this task since we're executing off-main
        """);
        source.replace("after ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/j", "before ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/b0", """
                    CompoundTag nbttagcompound1 = nbttaglist.getCompound(j); CompoundTag sectionData = nbttagcompound1; // Paper
        """);
        source.insert("after ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/datapaletteblock", """
                        // Paper start - Anti-Xray - Add preset block states
                        BlockState[] presetBlockStates = world.chunkPacketBlockController.getPresetBlockStates(world, chunkPos, b0 << 4);
        """);
        source.replace("ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/access BLOCK_STATE_CODEC", """
                            Codec<PalettedContainer<BlockState>> blockStateCodec = presetBlockStates == null ? ChunkSerializer.BLOCK_STATE_CODEC : PalettedContainer.codec(Block.BLOCK_STATE_REGISTRY, BlockState.CODEC, PalettedContainer.Strategy.SECTION_STATES, Blocks.AIR.defaultBlockState(), presetBlockStates);
                            dataresult = blockStateCodec.parse(NbtOps.INSTANCE, nbttagcompound1.getCompound("block_states")).promotePartial((s) -> {
        """);
        source.replace("ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/call defaultBlockState", """
                            datapaletteblock = new PalettedContainer<>(Block.BLOCK_STATE_REGISTRY, Blocks.AIR.defaultBlockState(), PalettedContainer.Strategy.SECTION_STATES, presetBlockStates);
                            // Paper end
        """);
        source.replace("ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/call asHolderIdMap", """
                            datapaletteblock1 = new PalettedContainer<>(iregistry.asHolderIdMap(), iregistry.getHolderOrThrow(Biomes.PLAINS), PalettedContainer.Strategy.SECTION_BIOMES, null); // Paper - Anti-Xray - Add preset biomes);
        """);
        source.insert("after ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/array_access", """
                        tasksToExecuteOnMain.add(() -> { // Paper - delay this task since we're executing off-main
        """);
        source.insert("after ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/call checkConsistencyWithBlocks", """
                        }); // Paper - delay this task since we're executing off-main
        """);
        source.replace("before ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/if [7/18]", "tail ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/block [13/41]", """
                        // Paper start - rewrite light engine
                        int y = sectionData.getByte("Y");

                        if (sectionData.contains("BlockLight", 7)) {
                            // this is where our diff is
                            blockNibbles[y - minSection] = new ca.spottedleaf.starlight.common.light.SWMRNibbleArray(sectionData.getByteArray("BlockLight").clone(), sectionData.getInt(BLOCKLIGHT_STATE_TAG)); // clone for data safety
                        } else {
                            blockNibbles[y - minSection] = new ca.spottedleaf.starlight.common.light.SWMRNibbleArray(null, sectionData.getInt(BLOCKLIGHT_STATE_TAG));
        """);
        source.replace("before ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/use flag1", "after ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/access SKY", """
                        if (canReadSky) {
                            if (sectionData.contains("SkyLight", 7)) {
                                // we store under the same key so mod programs editing nbt
                                // can still read the data, hopefully.
                                // however, for compatibility we store chunks as unlit so vanilla
                                // is forced to re-light them if it encounters our data. It's too much of a burden
                                // to try and maintain compatibility with a broken and inferior skylight management system.
                                skyNibbles[y - minSection] = new ca.spottedleaf.starlight.common.light.SWMRNibbleArray(sectionData.getByteArray("SkyLight").clone(), sectionData.getInt(SKYLIGHT_STATE_TAG)); // clone for data safety
                            } else {
                                skyNibbles[y - minSection] = new ca.spottedleaf.starlight.common.light.SWMRNibbleArray(null, sectionData.getInt(SKYLIGHT_STATE_TAG));
                            }
        """);
        source.insert("after ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/if [8/18]", """
                        // Paper end - rewrite light engine
        """);
        source.insert("after ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/call getLevel", """
                    ((LevelChunk)object).setBlockNibbles(blockNibbles); // Paper - replace light impl
                    ((LevelChunk)object).setSkyNibbles(skyNibbles); // Paper - replace light impl
        """);
        source.insert("after ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/protochunk", """
                    protochunk.setBlockNibbles(blockNibbles); // Paper - replace light impl
                    protochunk.setSkyNibbles(skyNibbles); // Paper - replace light impl
        """);
        source.replace("before ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/use flag2", "after ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/minus", """
                    if (!flag) { // Paper - fix incorrect parsing of blocks that emit light - it should always parse it, unless the chunk is marked as lit
                        // Paper start - let's make sure the implementation isn't as slow as possible
                        int offX = chunkPos.x << 4;
                        int offZ = chunkPos.z << 4;
        """);
        source.replace("before ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/block [26/41]", "after ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/blockposition", """
                        int minChunkSection = io.papermc.paper.util.WorldUtil.getMinSection(world);
                        int maxChunkSection = io.papermc.paper.util.WorldUtil.getMaxSection(world);
        """);
        source.replace("before ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/call getBlockState", "tail ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/block [27/41]", """
                        LevelChunkSection[] sections = achunksection;
                        for (int sectionY = minChunkSection; sectionY <= maxChunkSection; ++sectionY) {
                            LevelChunkSection section = sections[sectionY - minChunkSection];
                            if (section == null || section.hasOnlyAir()) {
                                // no sources in empty sections
                                continue;
                            }
                            int offY = sectionY << 4;

                            for (int index = 0; index < (16 * 16 * 16); ++index) {
                                if (section.states.get(index).getLightEmission() <= 0) {
                                    continue;
                                }

                                // index = x | (z << 4) | (y << 8)
                                protochunk.addLight(new BlockPos(offX | (index & 15), offY | (index >>> 8), offZ | ((index >>> 4) & 15)));
        """);
        source.insert("tail ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/block [25/41]", """
                        // Paper end
        """);
        source.replace("ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/new ImposterProtoChunk", """
                    return new InProgressChunkHolder(new ImposterProtoChunk((LevelChunk) object, false), tasksToExecuteOnMain); // Paper - Async chunk loading
        """);
        source.replace("before ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/return [6/6]", "tail ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)/block [36/41]", """
                    return new InProgressChunkHolder(protochunk1, tasksToExecuteOnMain); // Paper - Async chunk loading
        """);
        source.insert("after ChunkSerializer/read(ServerLevel, PoiManager, ChunkPos, CompoundTag)", """

            // Paper start - async chunk save for unload
            public record AsyncSaveData(
                DataLayer[] blockLight,
                DataLayer[] skyLight,
                Tag blockTickList, // non-null if we had to go to the server's tick list
                Tag fluidTickList, // non-null if we had to go to the server's tick list
                ListTag blockEntities,
                long worldTime
            ) {}

            // must be called sync
            public static AsyncSaveData getAsyncSaveData(ServerLevel world, ChunkAccess chunk) {
                org.spigotmc.AsyncCatcher.catchOp("preparation of chunk data for async save");
                ChunkPos chunkPos = chunk.getPos();

                ThreadedLevelLightEngine lightenginethreaded = world.getChunkSource().getLightEngine();

                DataLayer[] blockLight = new DataLayer[lightenginethreaded.getMaxLightSection() - lightenginethreaded.getMinLightSection()];
                DataLayer[] skyLight = new DataLayer[lightenginethreaded.getMaxLightSection() - lightenginethreaded.getMinLightSection()];

                for (int i = lightenginethreaded.getMinLightSection(); false && i < lightenginethreaded.getMaxLightSection(); ++i) { // Paper - don't run loop, we don't need to - light data is per chunk now
                    DataLayer blockArray = lightenginethreaded.getLayerListener(LightLayer.BLOCK).getDataLayerData(SectionPos.of(chunkPos, i));
                    DataLayer skyArray = lightenginethreaded.getLayerListener(LightLayer.SKY).getDataLayerData(SectionPos.of(chunkPos, i));

                    // copy data for safety
                    if (blockArray != null) {
                        blockArray = blockArray.copy();
                    }
                    if (skyArray != null) {
                        skyArray = skyArray.copy();
                    }

                    blockLight[i - lightenginethreaded.getMinLightSection()] = blockArray;
                    skyLight[i - lightenginethreaded.getMinLightSection()] = skyArray;
                }

                final CompoundTag tickLists = new CompoundTag();
                ChunkSerializer.saveTicks(world, tickLists, chunk.getTicksForSerialization());

                ListTag blockEntitiesSerialized = new ListTag();
                for (final BlockPos blockPos : chunk.getBlockEntitiesPos()) {
                    final CompoundTag blockEntityNbt = chunk.getBlockEntityNbtForSaving(blockPos);
                    if (blockEntityNbt != null) {
                        blockEntitiesSerialized.add(blockEntityNbt);
                    }
                }

                return new AsyncSaveData(
                    blockLight,
                    skyLight,
                    tickLists.get(BLOCK_TICKS_TAG),
                    tickLists.get(FLUID_TICKS_TAG),
                    blockEntitiesSerialized,
                    world.getGameTime()
                );
            }
            // Paper end
        """);
        source.replace("head ChunkSerializer/makeBiomeCodec(Registry<Biome>)", "tail ChunkSerializer/makeBiomeCodec(Registry<Biome>)", """
                return PalettedContainer.codec(biomeRegistry.asHolderIdMap(), biomeRegistry.holderByNameCodec(), PalettedContainer.Strategy.SECTION_BIOMES, biomeRegistry.getHolderOrThrow(Biomes.PLAINS), null); // Paper - Anti-Xray - Add preset biomes
        """);
        source.insert("head ChunkSerializer/write(ServerLevel, ChunkAccess)", """
                // Paper start
                return saveChunk(world, chunk, null);
            }
            public static CompoundTag saveChunk(ServerLevel world, ChunkAccess chunk, @org.checkerframework.checker.nullness.qual.Nullable AsyncSaveData asyncsavedata) {
                // Paper end
                // Paper start - rewrite light impl
                final int minSection = io.papermc.paper.util.WorldUtil.getMinLightSection(world);
                final int maxSection = io.papermc.paper.util.WorldUtil.getMaxLightSection(world);
                ca.spottedleaf.starlight.common.light.SWMRNibbleArray[] blockNibbles = chunk.getBlockNibbles();
                ca.spottedleaf.starlight.common.light.SWMRNibbleArray[] skyNibbles = chunk.getSkyNibbles();
                // Paper end - rewrite light impl
        """);
        source.replace("ChunkSerializer/write(ServerLevel, ChunkAccess)/call getGameTime", """
                nbttagcompound.putLong("LastUpdate", asyncsavedata != null ? asyncsavedata.worldTime : world.getGameTime()); // Paper - async chunk unloading // Paper - diff on change
        """);
        source.replace("after ChunkSerializer/write(ServerLevel, ChunkAccess)/flag1", "after ChunkSerializer/write(ServerLevel, ChunkAccess)/nibblearray1", """
                    // Paper - replace light engine
        """);
        source.replace("before ChunkSerializer/write(ServerLevel, ChunkAccess)/conditional_or", "after ChunkSerializer/write(ServerLevel, ChunkAccess)/nbttagcompound1", """
                    // Paper start - replace light engine
                    ca.spottedleaf.starlight.common.light.SWMRNibbleArray.SaveState blockNibble = blockNibbles[i - minSection].getSaveState();
                    ca.spottedleaf.starlight.common.light.SWMRNibbleArray.SaveState skyNibble = skyNibbles[i - minSection].getSaveState();
                    if (flag1 || blockNibble != null || skyNibble != null) {
                        // Paper end - replace light engine
                        CompoundTag nbttagcompound1 = new CompoundTag(); CompoundTag section = nbttagcompound1; // Paper
        """);
        source.replace("before ChunkSerializer/write(ServerLevel, ChunkAccess)/if [6/14]", "tail ChunkSerializer/write(ServerLevel, ChunkAccess)/block [10/21]", """
                        // Paper start
                        // we store under the same key so mod programs editing nbt
                        // can still read the data, hopefully.
                        // however, for compatibility we store chunks as unlit so vanilla
                        // is forced to re-light them if it encounters our data. It's too much of a burden
                        // to try and maintain compatibility with a broken and inferior skylight management system.

                        if (blockNibble != null) {
                            if (blockNibble.data != null) {
                                section.putByteArray("BlockLight", blockNibble.data);
                            }
                            section.putInt(BLOCKLIGHT_STATE_TAG, blockNibble.state);
        """);
        source.replace("before ChunkSerializer/write(ServerLevel, ChunkAccess)/if [7/14]", "tail ChunkSerializer/write(ServerLevel, ChunkAccess)/block [11/21]", """
                        if (skyNibble != null) {
                            if (skyNibble.data != null) {
                                section.putByteArray("SkyLight", skyNibble.data);
                            }
                            section.putInt(SKYLIGHT_STATE_TAG, skyNibble.state);
        """);
        source.insert("after ChunkSerializer/write(ServerLevel, ChunkAccess)/if [7/14]", """
                        // Paper end
        """);
        source.replace("ChunkSerializer/write(ServerLevel, ChunkAccess)/call putBoolean", """
                    nbttagcompound.putInt(STARLIGHT_VERSION_TAG, STARLIGHT_LIGHT_VERSION); // Paper
                    nbttagcompound.putBoolean("isLightOn", false); // Paper - set to false but still store, this allows us to detect --eraseCache (as eraseCache _removes_)
        """);
        source.replace("before ChunkSerializer/write(ServerLevel, ChunkAccess)/nbttaglist1", "after ChunkSerializer/write(ServerLevel, ChunkAccess)/iterator", """
                // Paper start
                ListTag nbttaglist1;
                Iterator<BlockPos> iterator;
                if (asyncsavedata != null) {
                    nbttaglist1 = asyncsavedata.blockEntities;
                    iterator = java.util.Collections.emptyIterator();
                } else {
                    nbttaglist1 = new ListTag();
                    iterator = chunk.getBlockEntitiesPos().iterator();
                }
                // Paper end
        """);
        source.insert("before ChunkSerializer/write(ServerLevel, ChunkAccess)/call saveTicks", """
                // Paper start
                if (asyncsavedata != null) {
                    nbttagcompound.put(BLOCK_TICKS_TAG, asyncsavedata.blockTickList);
                    nbttagcompound.put(FLUID_TICKS_TAG, asyncsavedata.fluidTickList);
                } else {
        """);
        source.insert("after ChunkSerializer/write(ServerLevel, ChunkAccess)/call saveTicks", """
                }
                // Paper end
        """);
        source.insert("before ChunkSerializer/getChunkTypeFromTag(CompoundTag)", """
            // Paper start
            public static @Nullable ChunkStatus getStatus(@Nullable CompoundTag compound) {
                if (compound == null) {
                    return null;
                }

                // Note: Copied from below
                return ChunkStatus.getStatus(compound.getString("Status"));
            }
            // Paper end

        """);
        source.replace("after ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag)/chunk", "before ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag)/if [1/4]", "");
        source.replace("after ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag)/if [1/4]", "after ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag)/call stopTiming [1/2]", "");
        source.replace("before ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag)/call startTiming [2/2]", "before ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag)/if [2/4]", "");
        source.replace("after ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag)/if [2/4]", "after ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag)/call stopTiming [2/2]", "");
    }
}
