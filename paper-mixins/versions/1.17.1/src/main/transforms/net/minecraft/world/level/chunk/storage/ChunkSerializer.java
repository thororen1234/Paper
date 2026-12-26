package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkSerializer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access ShortTag", """
        import net.minecraft.nbt.Tag;
        """);
        source.insert("before ChunkSerializer/LOGGER", """
            // Paper start - replace light engine impl
            private static final int STARLIGHT_LIGHT_VERSION = 5;

            private static final String BLOCKLIGHT_STATE_TAG = "starlight.blocklight_state";
            private static final String SKYLIGHT_STATE_TAG = "starlight.skylight_state";
            private static final String STARLIGHT_VERSION_TAG = "starlight.light_version";
            // Paper end - replace light engine impl
            // Paper start
            // TODO: Check on update
            public static long getLastWorldSaveTime(CompoundTag chunkData) {
                CompoundTag levelData = chunkData.getCompound("Level");
                return levelData.getLong("LastUpdate");
            }
            // Paper end

        """);
        source.insert("before ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)", """
            // Paper start - guard against serializing mismatching coordinates
            // TODO Note: This needs to be re-checked each update
            public static ChunkPos getChunkCoordinate(CompoundTag chunkData) {
                CompoundTag levelData = chunkData.getCompound("Level");
                return new ChunkPos(levelData.getInt("xPos"), levelData.getInt("zPos"));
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
        source.insert("head ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)", """
                // Paper start - add variant for async calls
                InProgressChunkHolder holder = loadChunk(world, structureManager, poiStorage, pos, nbt, true);
                holder.tasks.forEach(Runnable::run);
                return holder.protoChunk;
            }

            // Paper start
            private static final int CURRENT_DATA_VERSION = SharedConstants.getCurrentVersion().getWorldVersion();
            private static final boolean JUST_CORRUPT_IT = Boolean.getBoolean("Paper.ignoreWorldDataVersion");
            // Paper end

            public static InProgressChunkHolder loadChunk(ServerLevel world, StructureManager structureManager, PoiManager poiStorage, ChunkPos pos, CompoundTag nbt, boolean distinguish) {
                java.util.ArrayDeque<Runnable> tasksToExecuteOnMain = new java.util.ArrayDeque<>();
                // Paper end
        """);
        source.insert("after ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/chunkgenerator", """
                // Paper start - Do NOT attempt to load chunks saved with newer versions
                if (nbt.contains("DataVersion", 99)) {
                    int dataVersion = nbt.getInt("DataVersion");
                    if (!JUST_CORRUPT_IT && dataVersion > CURRENT_DATA_VERSION) {
                        new RuntimeException("Server attempted to load chunk saved with newer version of minecraft! " + dataVersion + " > " + CURRENT_DATA_VERSION).printStackTrace();
                        System.exit(1);
                    }
                }
                // Paper end
        """);
        source.replace("before ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/nbttagcompound1", "after ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/call getInt", """
                CompoundTag nbttagcompound1 = nbt.getCompound("Level"); // Paper - diff on change, see ChunkSerializer#getChunkCoordinate // Paper - diff on change
                ChunkPos chunkcoordintpair1 = new ChunkPos(nbttagcompound1.getInt("xPos"), nbttagcompound1.getInt("zPos")); // Paper - diff on change, see ChunkSerializer#getChunkCoordinate
        """);
        source.replace("ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/flag", """
                boolean flag = getStatus(nbt).isOrAfter(ChunkStatus.LIGHT) && nbttagcompound1.get("isLightOn") != null && nbttagcompound1.getInt(STARLIGHT_VERSION_TAG) == STARLIGHT_LIGHT_VERSION; // Paper
        """);
        source.insert("after ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/lightengine", """
                // Paper start
                ca.spottedleaf.starlight.light.SWMRNibbleArray[] blockNibbles = ca.spottedleaf.starlight.light.StarLightEngine.getFilledEmptyLight(world); // Paper - replace light impl
                ca.spottedleaf.starlight.light.SWMRNibbleArray[] skyNibbles = ca.spottedleaf.starlight.light.StarLightEngine.getFilledEmptyLight(world); // Paper - replace light impl
                final int minSection = io.papermc.paper.util.WorldUtil.getMinLightSection(world);
                final int maxSection = io.papermc.paper.util.WorldUtil.getMaxLightSection(world);
                boolean canReadSky = world.dimensionType().hasSkyLight();
                // Paper end
        """);
        source.insert("before ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/call retainData", """
                    tasksToExecuteOnMain.add(() -> { // Paper - delay this task since we're executing off-main
        """);
        source.insert("after ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/call retainData", """
                    }); // Paper - delay this task since we're executing off-main
        """);
        source.replace("after ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/j", "before ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/b0", """
                    CompoundTag nbttagcompound2 = nbttaglist.getCompound(j); CompoundTag sectionData = nbttagcompound2; // Paper
        """);
        source.replace("ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/chunksection", """
                        LevelChunkSection chunksection = new LevelChunkSection(b0, null, world, false); // Paper - Anti-Xray - Add parameters and don't initialize because it's done in the line below internally
        """);
        source.insert("before ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/call checkConsistencyWithBlocks", """
                        tasksToExecuteOnMain.add(() -> { // Paper - delay this task since we're executing off-main
        """);
        source.insert("after ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/call checkConsistencyWithBlocks", """
                        }); // Paper - delay this task since we're executing off-main
        """);
        source.replace("before ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/if [6/17]", "tail ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/block [10/36]", """
                        // Paper start - rewrite light engine
                        int y = sectionData.getByte("Y");

                        if (sectionData.contains("BlockLight", 7)) {
                            // this is where our diff is
                            blockNibbles[y - minSection] = new ca.spottedleaf.starlight.light.SWMRNibbleArray(sectionData.getByteArray("BlockLight").clone(), sectionData.getInt(BLOCKLIGHT_STATE_TAG)); // clone for data safety
                        } else {
                            blockNibbles[y - minSection] = new ca.spottedleaf.starlight.light.SWMRNibbleArray(null, sectionData.getInt(BLOCKLIGHT_STATE_TAG));
        """);
        source.replace("before ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/use flag1", "after ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/access SKY", """
                        if (canReadSky) {
                            if (sectionData.contains("SkyLight", 7)) {
                                // we store under the same key so mod programs editing nbt
                                // can still read the data, hopefully.
                                // however, for compatibility we store chunks as unlit so vanilla
                                // is forced to re-light them if it encounters our data. It's too much of a burden
                                // to try and maintain compatibility with a broken and inferior skylight management system.
                                skyNibbles[y - minSection] = new ca.spottedleaf.starlight.light.SWMRNibbleArray(sectionData.getByteArray("SkyLight").clone(), sectionData.getInt(SKYLIGHT_STATE_TAG)); // clone for data safety
                            } else {
                                skyNibbles[y - minSection] = new ca.spottedleaf.starlight.light.SWMRNibbleArray(null, sectionData.getInt(SKYLIGHT_STATE_TAG));
                            }
        """);
        source.insert("after ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/if [7/17]", """
                        // Paper end - rewrite light engine
        """);
        source.replace("before ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/chunk", "after ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/new LevelChunk", """
                    object = new LevelChunk(world.getLevel(), pos, biomestorage, chunkconverter, (TickList) object1, (TickList) object2, k, achunksection, // Paper start - fix massive nbt memory leak due to lambda. move lambda into a container method to not leak scope. Only clone needed NBT keys.
                        createLoadEntitiesConsumer(new SafeNBTCopy(nbttagcompound1, "TileEntities", "Entities", "ChunkBukkitValues")) // Paper - move CB Chunk PDC into here
                    );// Paper end
                    ((LevelChunk)object).setBlockNibbles(blockNibbles); // Paper - replace light impl
                    ((LevelChunk)object).setSkyNibbles(skyNibbles); // Paper - replace light impl
        """);
        source.replace("ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/protochunk", """
                    ProtoChunk protochunk = new ProtoChunk(pos, chunkconverter, achunksection, protochunkticklist, protochunkticklist1, world, world); // Paper - add level
                    protochunk.setBlockNibbles(blockNibbles); // Paper - replace light impl
                    protochunk.setSkyNibbles(skyNibbles); // Paper - replace light impl
        """);
        source.replace("before ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/access LIGHT", "after ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/minus", """
                    if (!flag) { // Paper - fix incorrect parsing of blocks that emit light - it should always parse it, unless the chunk is marked as lit
                        // Paper start - let's make sure the implementation isn't as slow as possible
                        int offX = pos.x << 4;
                        int offZ = pos.z << 4;
        """);
        source.replace("before ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/block [22/36]", "after ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/blockposition", """
                        int minChunkSection = io.papermc.paper.util.WorldUtil.getMinSection(world);
                        int maxChunkSection = io.papermc.paper.util.WorldUtil.getMaxSection(world);
        """);
        source.replace("before ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/not_equal_to", "tail ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/block [23/36]", """
                        LevelChunkSection[] sections = achunksection;
                        for (int sectionY = minChunkSection; sectionY <= maxChunkSection; ++sectionY) {
                            LevelChunkSection section = sections[sectionY - minChunkSection];
                            if (section == null || section.isEmpty()) {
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
        source.insert("tail ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/block [21/36]", """
                        // Paper end
        """);
        source.replace("ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/new ImposterProtoChunk", """
                    return new InProgressChunkHolder(new ImposterProtoChunk((LevelChunk) object), tasksToExecuteOnMain); // Paper - Async chunk loading
        """);
        source.replace("before ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/return [4/4]", "tail ChunkSerializer/read(ServerLevel, StructureManager, PoiManager, ChunkPos, CompoundTag)/block [31/36]", """
                    return new InProgressChunkHolder(protochunk1, tasksToExecuteOnMain); // Paper - Async chunk loading
                }
            }
            // Paper start

            /**
             * This wrapper will error out if any key is accessed that wasn't copied so we can catch it easy on an update
             */
            private static class SafeNBTCopy extends CompoundTag {
                private final java.util.Set<String> keys = new java.util.HashSet<String>();
                public SafeNBTCopy(CompoundTag base, String... keys) {
                    for (String key : keys) {
                        this.keys.add(key);
                        final Tag nbtBase = base.get(key);
                        if (nbtBase != null) {
                            this.put(key, nbtBase);
                        }
                    }
                }

                @Override
                public boolean contains(String key) {
                    if (super.contains(key)) {
                        return true;
                    } else if (keys.contains(key)) {
                        return false;
                    }
                    throw new IllegalStateException("Missing Key " + key + " in SafeNBTCopy");
                }

                @Override
                public boolean contains(String key, int type) {
                    return contains(key) && super.contains(key, type);
                }
            }
            private static java.util.function.Consumer<LevelChunk> createLoadEntitiesConsumer(CompoundTag nbt) {
                return (chunk) -> {
                    postLoadChunk(chunk.level, nbt, chunk);
                    // CraftBukkit start - load chunk persistent data from nbt
                    Tag persistentBase = nbt.get("ChunkBukkitValues");
                    if (persistentBase instanceof CompoundTag) {
                        chunk.persistentDataContainer.putAll((CompoundTag) persistentBase);
                    }
                    // CraftBukkit end
                };
            }
            // Paper end

            // Paper start - async chunk save for unload
            public static final class AsyncSaveData {
                public final DataLayer[] blockLight;
                public final DataLayer[] skyLight;

                public final ListTag blockTickList; // non-null if we had to go to the server's tick list
                public final ListTag fluidTickList; // non-null if we had to go to the server's tick list
                public final ListTag blockEntities;

                public final long worldTime;

                public AsyncSaveData(DataLayer[] blockLight, DataLayer[] skyLight,
                                     ListTag blockTickList, ListTag fluidTickList, ListTag blockEntities, long worldTime) {
                    this.blockLight = blockLight;
                    this.skyLight = skyLight;
                    this.blockTickList = blockTickList;
                    this.fluidTickList = fluidTickList;
                    this.blockEntities = blockEntities;
                    this.worldTime = worldTime;
        """);
        source.insert("before ChunkSerializer/write(ServerLevel, ChunkAccess)", """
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

                TickList<Block> blockTickList = chunk.getBlockTicks();

                ListTag blockTickListSerialized;
                if (blockTickList instanceof ProtoTickList || blockTickList instanceof ChunkTickList) {
                    blockTickListSerialized = null;
                } else {
                    blockTickListSerialized = world.getBlockTicks().save(chunkPos);
                }

                TickList<Fluid> fluidTickList = chunk.getLiquidTicks();

                ListTag fluidTickListSerialized;
                if (fluidTickList instanceof ProtoTickList || fluidTickList instanceof ChunkTickList) {
                    fluidTickListSerialized = null;
                } else {
                    fluidTickListSerialized = world.getLiquidTicks().save(chunkPos);
                }

                ListTag blockEntitiesSerialized = new ListTag();
                for (final BlockPos blockPos : chunk.getBlockEntitiesPos()) {
                    final CompoundTag blockEntityNbt = chunk.getBlockEntityNbtForSaving(blockPos);
                    if (blockEntityNbt != null) {
                        blockEntitiesSerialized.add(blockEntityNbt);
                    }
                }

                return new AsyncSaveData(blockLight, skyLight, blockTickListSerialized, fluidTickListSerialized, blockEntitiesSerialized, world.getGameTime());
            }

            private static final ThreadLocal<int[]> PALETTE_ARRAY = ThreadLocal.withInitial(() -> new int[4096]); // Paper - maintain a per-thread cache for saving palettes
        """);
        source.insert("head ChunkSerializer/write(ServerLevel, ChunkAccess)", """
                return saveChunk(world, chunk, null);
            }
            public static CompoundTag saveChunk(ServerLevel world, ChunkAccess chunk, AsyncSaveData asyncsavedata) {
                // Paper start - rewrite light impl
                final int minSection = io.papermc.paper.util.WorldUtil.getMinLightSection(world);
                final int maxSection = io.papermc.paper.util.WorldUtil.getMaxLightSection(world);
                ca.spottedleaf.starlight.light.SWMRNibbleArray[] blockNibbles = chunk.getBlockNibbles();
                ca.spottedleaf.starlight.light.SWMRNibbleArray[] skyNibbles = chunk.getSkyNibbles();
                // Paper end - rewrite light impl
                // Paper end
        """);
        source.replace("ChunkSerializer/write(ServerLevel, ChunkAccess)/call getGameTime", """
                nbttagcompound1.putLong("LastUpdate", asyncsavedata != null ? asyncsavedata.worldTime : world.getGameTime()); // Paper - async chunk unloading  // Paper - diff on change
        """);
        source.insert("before ChunkSerializer/write(ServerLevel, ChunkAccess)/i", """
                int[] is = PALETTE_ARRAY.get(); // Paper - use cached
        """);
        source.replace("after ChunkSerializer/write(ServerLevel, ChunkAccess)/call orElse", "after ChunkSerializer/write(ServerLevel, ChunkAccess)/nbttagcompound2", """
                    // Paper start - replace light engine
                    ca.spottedleaf.starlight.light.SWMRNibbleArray.SaveState blockNibble = blockNibbles[i - minSection].getSaveState();
                    ca.spottedleaf.starlight.light.SWMRNibbleArray.SaveState skyNibble = skyNibbles[i - minSection].getSaveState();
                    if (chunksection != LevelChunk.EMPTY_SECTION || blockNibble != null || skyNibble != null) {
                        // Paper end - replace light engine
                        CompoundTag nbttagcompound2 = new CompoundTag(); CompoundTag section = nbttagcompound2; // Paper
        """);
        source.replace("ChunkSerializer/write(ServerLevel, ChunkAccess)/call getStates", """
                            chunksection.getStates().write(nbttagcompound2, "Palette", "BlockStates", is); // Paper - reuse array
        """);
        source.replace("before ChunkSerializer/write(ServerLevel, ChunkAccess)/if [4/16]", "tail ChunkSerializer/write(ServerLevel, ChunkAccess)/block [7/24]", """
                        // Paper start - replace light engine
                        if (blockNibble != null) {
                            if (blockNibble.data != null) {
                                section.putByteArray("BlockLight", blockNibble.data);
                            }
                            section.putInt(BLOCKLIGHT_STATE_TAG, blockNibble.state);
        """);
        source.replace("before ChunkSerializer/write(ServerLevel, ChunkAccess)/if [5/16]", "tail ChunkSerializer/write(ServerLevel, ChunkAccess)/block [8/24]", """
                        if (skyNibble != null) {
                            if (skyNibble.data != null) {
                                section.putByteArray("SkyLight", skyNibble.data);
                            }
                            section.putInt(SKYLIGHT_STATE_TAG, skyNibble.state);
        """);
        source.insert("after ChunkSerializer/write(ServerLevel, ChunkAccess)/if [5/14]", """
                        // Paper end - replace light engine
        """);
        source.replace("ChunkSerializer/write(ServerLevel, ChunkAccess)/call putBoolean", """
                    nbttagcompound1.putInt(STARLIGHT_VERSION_TAG, STARLIGHT_LIGHT_VERSION); // Paper
                    nbttagcompound1.putBoolean("isLightOn", false); // Paper - set to false but still store, this allows us to detect --eraseCache (as eraseCache _removes_)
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
        source.insert("tail ChunkSerializer/write(ServerLevel, ChunkAccess)/block [17/24]", """
                    // Paper start - async chunk save for unload
                } else if (asyncsavedata != null) {
                    nbttagcompound1.put("TileTicks", asyncsavedata.blockTickList);
                    // Paper end
        """);
        source.insert("tail ChunkSerializer/write(ServerLevel, ChunkAccess)/block [20/24]", """
                    // Paper start - async chunk save for unload
                } else if (asyncsavedata != null) {
                    nbttagcompound1.put("LiquidTicks", asyncsavedata.fluidTickList);
                    // Paper end
        """);
        source.insert("before ChunkSerializer/getChunkTypeFromTag(CompoundTag)", """
            // Paper start
            public static ChunkStatus getStatus(CompoundTag compound) {
                if (compound == null) {
                    return null;
                }

                // Note: Copied from below
                return ChunkStatus.getStatus(compound.getCompound("Level").getString("Status"));
            }
            // Paper end

        """);
        source.replace("before ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag, LevelChunk)/call startTiming [1/2]", "before ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag, LevelChunk)/call contains", "");
        source.replace("before ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag, LevelChunk)/call stopTiming [1/2]", "before ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag, LevelChunk)/assignment [2/2]", "");
        source.replace("after ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag, LevelChunk)/for_loop", "after ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag, LevelChunk)/call stopTiming [2/2]", "");
    }
}
