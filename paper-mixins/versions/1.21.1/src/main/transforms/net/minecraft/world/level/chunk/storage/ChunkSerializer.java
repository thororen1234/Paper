package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkSerializer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head ChunkSerializer", """
            // Paper start - Attempt to recalculate regionfile header if it is corrupt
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
            // Paper end - Attempt to recalculate regionfile header if it is corrupt
        """);
        source.replace("before ChunkSerializer/call codecRW", "before ChunkSerializer/LOGGER", """
            public static final Codec<PalettedContainer<BlockState>> BLOCK_STATE_CODEC = PalettedContainer.codecRW(Block.BLOCK_STATE_REGISTRY, BlockState.CODEC, PalettedContainer.Strategy.SECTION_STATES, Blocks.AIR.defaultBlockState(), null); // Paper - Anti-Xray - Add preset block states
        """);
        source.insert("tail ChunkSerializer/<init>()", """
            // Paper start - Do not let the server load chunks from newer versions
            private static final int CURRENT_DATA_VERSION = net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion();
            private static final boolean JUST_CORRUPT_IT = Boolean.getBoolean("Paper.ignoreWorldDataVersion");
            // Paper end - Do not let the server load chunks from newer versions
        """);
        source.insert("before ChunkSerializer/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos, CompoundTag)", """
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

        """);
        source.replace("head ChunkSerializer/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos, CompoundTag)", "after ChunkSerializer/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos, CompoundTag)/call getInt", """
                // Paper start - Do not let the server load chunks from newer versions
                if (nbt.contains("DataVersion", net.minecraft.nbt.Tag.TAG_ANY_NUMERIC)) {
                    final int dataVersion = nbt.getInt("DataVersion");
                    if (!JUST_CORRUPT_IT && dataVersion > CURRENT_DATA_VERSION) {
                        new RuntimeException("Server attempted to load chunk saved with newer version of minecraft! " + dataVersion + " > " + CURRENT_DATA_VERSION).printStackTrace();
                        System.exit(1);
                    }
                }
                // Paper end - Do not let the server load chunks from newer versions
                ChunkPos chunkcoordintpair1 = new ChunkPos(nbt.getInt("xPos"), nbt.getInt("zPos")); // Paper - guard against serializing mismatching coordinates; diff on change, see ChunkSerializer#getChunkCoordinate
        """);
        source.insert("after ChunkSerializer/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos, CompoundTag)/datapaletteblock", """
                        // Paper start - Anti-Xray - Add preset block states
                        BlockState[] presetBlockStates = world.chunkPacketBlockController.getPresetBlockStates(world, chunkPos, b0);
        """);
        source.replace("ChunkSerializer/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos, CompoundTag)/access BLOCK_STATE_CODEC", """
                            Codec<PalettedContainer<BlockState>> blockStateCodec = presetBlockStates == null ? ChunkSerializer.BLOCK_STATE_CODEC : PalettedContainer.codecRW(Block.BLOCK_STATE_REGISTRY, BlockState.CODEC, PalettedContainer.Strategy.SECTION_STATES, Blocks.AIR.defaultBlockState(), presetBlockStates);
                            datapaletteblock = blockStateCodec.parse(NbtOps.INSTANCE, nbttagcompound1.getCompound("block_states")).promotePartial((s) -> {
        """);
        source.replace("ChunkSerializer/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos, CompoundTag)/call defaultBlockState", """
                            datapaletteblock = new PalettedContainer<>(Block.BLOCK_STATE_REGISTRY, Blocks.AIR.defaultBlockState(), PalettedContainer.Strategy.SECTION_STATES, presetBlockStates);
                            // Paper end
        """);
        source.replace("ChunkSerializer/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos, CompoundTag)/call asHolderIdMap", """
                            object = new PalettedContainer<>(iregistry.asHolderIdMap(), iregistry.getHolderOrThrow(Biomes.PLAINS), PalettedContainer.Strategy.SECTION_BIOMES, null); // Paper - Anti-Xray - Add preset biomes
        """);
        source.replace("ChunkSerializer/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos, CompoundTag)/call checkConsistencyWithBlocks", """
                        // Paper - rewrite chunk system - moved to final load stage
        """);
        source.insert("before ChunkSerializer/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos, CompoundTag)/if [16/16]", """
                ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.loadLightHook(world, chunkPos, nbt, (ChunkAccess)object1); // Paper - rewrite chunk system - note: it's ok to pass the raw value instead of wrapped

        """);
        source.insert("before ChunkSerializer/read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos, CompoundTag)/call setBlockEntityNbt", """
                        // Paper start - do not read tile entities positioned outside the chunk
                        BlockPos blockposition = BlockEntity.getPosFromTag(nbttagcompound4);
                        if ((blockposition.getX() >> 4) != chunkPos.x || (blockposition.getZ() >> 4) != chunkPos.z) {
                            LOGGER.warn("Tile entity serialized in chunk " + chunkPos + " in world '" + world.getWorld().getName() + "' positioned at " + blockposition + " is located outside of the chunk");
                            continue;
                        }
                        // Paper end - do not read tile entities positioned outside the chunk
        """);
        source.replace("head ChunkSerializer/makeBiomeCodecRW(Registry<Biome>)", "tail ChunkSerializer/makeBiomeCodecRW(Registry<Biome>)", """
                return PalettedContainer.codecRW(iregistry.asHolderIdMap(), iregistry.holderByNameCodec(), PalettedContainer.Strategy.SECTION_BIOMES, iregistry.getHolderOrThrow(Biomes.PLAINS), null); // Paper - Anti-Xray - Add preset biomes
        """);
        source.insert("before ChunkSerializer/write(ServerLevel, ChunkAccess)", """
            // Paper start - async chunk saving
            // must be called sync
            public static ca.spottedleaf.moonrise.patches.chunk_system.async_save.AsyncChunkSaveData getAsyncSaveData(ServerLevel world, ChunkAccess chunk) {
                ca.spottedleaf.moonrise.common.util.TickThread.ensureTickThread(world, chunk.locX, chunk.locZ, "Preparing async chunk save data");

                final CompoundTag tickLists = new CompoundTag();
                ChunkSerializer.saveTicks(world, tickLists, chunk.getTicksForSerialization());

                ListTag blockEntitiesSerialized = new ListTag();
                for (final BlockPos blockPos : chunk.getBlockEntitiesPos()) {
                    final CompoundTag blockEntityNbt = chunk.getBlockEntityNbtForSaving(blockPos, world.registryAccess());
                    if (blockEntityNbt != null) {
                        blockEntitiesSerialized.add(blockEntityNbt);
                    }
                }

                return new ca.spottedleaf.moonrise.patches.chunk_system.async_save.AsyncChunkSaveData(
                    tickLists.get(BLOCK_TICKS_TAG),
                    tickLists.get(FLUID_TICKS_TAG),
                    blockEntitiesSerialized,
                    world.getGameTime()
                );
             }
            // Paper end - async chunk saving

        """);
        source.insert("head ChunkSerializer/write(ServerLevel, ChunkAccess)", """
                // Paper start - async chunk saving
                return saveChunk(world, chunk, null);
            }
            public static CompoundTag saveChunk(ServerLevel world, ChunkAccess chunk, ca.spottedleaf.moonrise.patches.chunk_system.async_save.AsyncChunkSaveData asyncsavedata) {
                // Paper end - async chunk saving
        """);
        source.replace("ChunkSerializer/write(ServerLevel, ChunkAccess)/call getGameTime", """
                nbttagcompound.putLong("LastUpdate", asyncsavedata != null ? asyncsavedata.worldTime() : world.getGameTime()); // Paper - async chunk saving // Paper - diff on change
        """);
        source.replace("before ChunkSerializer/write(ServerLevel, ChunkAccess)/nbttaglist1", "after ChunkSerializer/write(ServerLevel, ChunkAccess)/iterator", """
                // Paper start - async chunk saving
                ListTag nbttaglist1;
                Iterator<BlockPos> iterator;
                if (asyncsavedata != null) {
                    nbttaglist1 = asyncsavedata.blockEntities();
                    iterator = java.util.Collections.emptyIterator();
                } else {
                    nbttaglist1 = new ListTag();
                    iterator = chunk.getBlockEntitiesPos().iterator();
                }
                // Paper end - async chunk saving
        """);
        source.insert("before ChunkSerializer/write(ServerLevel, ChunkAccess)/call saveTicks", """
                // Paper start
                if (asyncsavedata != null) {
                    nbttagcompound.put(BLOCK_TICKS_TAG, asyncsavedata.blockTickList());
                    nbttagcompound.put(FLUID_TICKS_TAG, asyncsavedata.fluidTickList());
                } else {
        """);
        source.insert("after ChunkSerializer/write(ServerLevel, ChunkAccess)/call saveTicks", """
                }
                // Paper end
        """);
        source.insert("before ChunkSerializer/write(ServerLevel, ChunkAccess)/return", """
                ca.spottedleaf.moonrise.patches.starlight.util.SaveUtil.saveLightHook(world, chunk, nbttagcompound); // Paper - rewrite chunk system
        """);
        source.replace("after ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag)/chunk", "before ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag)/if [1/4]", "");
        source.replace("ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag)/call loadEntitiesRecursive", """
                        world.addLegacyChunkEntities(EntityType.loadEntitiesRecursive(nbttaglist, world), chunk.getPos()); // Paper - rewrite chunk system
        """);
        source.replace("after ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag)/if [1/4]", "after ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag)/call stopTiming [1/2]", "");
        source.replace("before ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag)/call startTiming [2/2]", "before ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag)/if [2/4]", "");
        source.insert("before ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag)/use flag", """
                            // Paper start - do not read tile entities positioned outside the chunk
                            BlockPos blockposition = BlockEntity.getPosFromTag(nbttagcompound1); // moved up
                            ChunkPos chunkPos = chunk.getPos();
                            if ((blockposition.getX() >> 4) != chunkPos.x || (blockposition.getZ() >> 4) != chunkPos.z) {
                                LOGGER.warn("Tile entity serialized in chunk " + chunkPos + " in world '" + world.getWorld().getName() + "' positioned at " + blockposition + " is located outside of the chunk");
                                continue;
                            }
                            // Paper end - do not read tile entities positioned outside the chunk

        """);
        source.replace("before ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag)/blockposition", "before ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag)/tileentity", """
                                // Paper - do not read tile entities positioned outside the chunk; move up
        """);
        source.replace("after ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag)/if [2/4]", "after ChunkSerializer/postLoadChunk(ServerLevel, CompoundTag)/call stopTiming [2/2]", "");
    }
}
