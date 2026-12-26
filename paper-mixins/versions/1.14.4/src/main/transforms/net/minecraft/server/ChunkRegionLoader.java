package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkRegionLoader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use com", """
        import co.aikar.timings.Timings;
        """);
        source.insert("before access Arrays", """
        import java.util.ArrayDeque; // Paper
        """);
        source.insert("before ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)", """
            // Paper start
            public static final class InProgressChunkHolder {

                public final ProtoChunk protoChunk;
                public final ArrayDeque<Runnable> tasks;

                public NBTTagCompound poiData;

                public InProgressChunkHolder(final ProtoChunk protoChunk, final ArrayDeque<Runnable> tasks) {
                    this.protoChunk = protoChunk;
                    this.tasks = tasks;
                }
            }

        """);
        source.insert("head ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)", """
                InProgressChunkHolder holder = loadChunk(worldserver, definedstructuremanager, villageplace, chunkcoordintpair, nbttagcompound, true);
                holder.tasks.forEach(Runnable::run);
                return holder.protoChunk;
            }

             // Paper start
             private static final int CURRENT_DATA_VERSION = SharedConstants.getGameVersion().getWorldVersion();
             private static final boolean JUST_CORRUPT_IT = Boolean.getBoolean("Paper.ignoreWorldDataVersion");
             // Paper end

            public static InProgressChunkHolder loadChunk(WorldServer worldserver, DefinedStructureManager definedstructuremanager, VillagePlace villageplace, ChunkCoordIntPair chunkcoordintpair, NBTTagCompound nbttagcompound, boolean distinguish) {
                ArrayDeque<Runnable> tasksToExecuteOnMain = new ArrayDeque<>();
                // Paper end
                // Paper start - Do NOT attempt to load chunks saved with newer versions
                if (nbttagcompound.hasKeyOfType("DataVersion", 3)) {
                    int dataVersion = nbttagcompound.getInt("DataVersion");
                    if (!JUST_CORRUPT_IT && dataVersion > CURRENT_DATA_VERSION) {
                        new RuntimeException("Server attempted to load chunk saved with newer version of minecraft! " + dataVersion + " > " + CURRENT_DATA_VERSION).printStackTrace();
                        System.exit(1);
                    }
                }
                // Paper end
        """);
        source.replace("head ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/block [10/40]", "tail ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/block [10/40]", """
                    tasksToExecuteOnMain.add(() -> { // Paper - delay this task since we're executing off-main
                        lightengine.b(chunkcoordintpair, true);
                    }); // Paper - delay this task since we're executing off-main
        """);
        source.replace("ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/left_shift", """
                        ChunkSection chunksection = new ChunkSection(b0 << 4, null, worldserver, false); // Paper - Anti-Xray
        """);
        source.replace("ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/use villageplace", """
                        tasksToExecuteOnMain.add(() -> { // Paper - delay this task since we're executing off-main
                            villageplace.a(chunkcoordintpair, chunksection);
                        }); // Paper - delay this task since we're executing off-main
        """);
        source.replace("head ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/block [15/40]", "tail ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/block [15/40]", """
                            // Paper start - delay this task since we're executing off-main
                            NibbleArray blockLight = new NibbleArray(nbttagcompound2.getByteArray("BlockLight"));
                            // Note: We move the block light nibble array creation here for perf & in case the compound is modified
                            tasksToExecuteOnMain.add(() -> {
                                lightengine.a(EnumSkyBlock.BLOCK, SectionPosition.a(chunkcoordintpair, b0), blockLight);
                            });
                            // Paper end
        """);
        source.replace("after ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/use flag2", "after ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/access SKY", """
                            // Paper start - delay this task since we're executing off-main
                            NibbleArray skyLight = new NibbleArray(nbttagcompound2.getByteArray("SkyLight"));
                            // Note: We move the block light nibble array creation here for perf & in case the compound is modified
                            tasksToExecuteOnMain.add(() -> {
                                lightengine.a(EnumSkyBlock.SKY, SectionPosition.a(chunkcoordintpair, b0), skyLight);
                            });
                            // Paper end
        """);
        source.replace("after ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/assignment [5/22]", "after ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/assignment [6/22]", """
                        // function = IRegistry.BLOCK::getKey;
        """);
        source.replace("before ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/call a [6/17]", "tail ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/block [18/40]", """
                        object1 = TickListChunk.a(nbttaglist1, IRegistry.BLOCK::getKey, IRegistry.BLOCK::get);
        """);
        source.replace("after ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/assignment [10/22]", "after ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/assignment [11/22]", """
                        // function = IRegistry.FLUID::getKey;
        """);
        source.replace("before ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/call a [7/17]", "tail ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/block [20/40]", """
                        object2 = TickListChunk.a(nbttaglist1, IRegistry.FLUID::getKey, IRegistry.FLUID::get);
        """);
        source.replace("ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/protochunk", """
                    ProtoChunk protochunk = new ProtoChunk(chunkcoordintpair, chunkconverter, achunksection, protochunkticklist, protochunkticklist1, worldserver); // Paper - Anti-Xray
        """);
        source.replace("ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/new ProtoChunkExtension", """
                    return new InProgressChunkHolder(new ProtoChunkExtension((Chunk) object), tasksToExecuteOnMain); // Paper - Async chunk loading
        """);
        source.replace("before ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/return [4/4]", "tail ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/block [35/40]", """
                    return new InProgressChunkHolder(protochunk1, tasksToExecuteOnMain); // Paper - Async chunk loading
        """);
        source.insert("before ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)", """
            // Paper start - async chunk save for unload
            public static final class AsyncSaveData {
                public final NibbleArray[] blockLight; // null or size of 17 (for indices -1 through 15)
                public final NibbleArray[] skyLight;

                public final NBTTagList blockTickList; // non-null if we had to go to the server's tick list
                public final NBTTagList fluidTickList; // non-null if we had to go to the server's tick list

                public final long worldTime;

                public AsyncSaveData(NibbleArray[] blockLight, NibbleArray[] skyLight, NBTTagList blockTickList, NBTTagList fluidTickList,
                                     long worldTime) {
                    this.blockLight = blockLight;
                    this.skyLight = skyLight;
                    this.blockTickList = blockTickList;
                    this.fluidTickList = fluidTickList;
                    this.worldTime = worldTime;
                }
            }

            // must be called sync
            public static AsyncSaveData getAsyncSaveData(WorldServer world, IChunkAccess chunk) {
                org.spigotmc.AsyncCatcher.catchOp("preparation of chunk data for async save");
                ChunkCoordIntPair chunkPos = chunk.getPos();

                LightEngineThreaded lightenginethreaded = world.getChunkProvider().getLightEngine();

                NibbleArray[] blockLight = new NibbleArray[17 - (-1)];
                NibbleArray[] skyLight = new NibbleArray[17 - (-1)];

                for (int i = -1; i < 17; ++i) {
                    NibbleArray blockArray = lightenginethreaded.a(EnumSkyBlock.BLOCK).a(SectionPosition.a(chunkPos, i));
                    NibbleArray skyArray = lightenginethreaded.a(EnumSkyBlock.SKY).a(SectionPosition.a(chunkPos, i));

                    // copy data for safety
                    if (blockArray != null) {
                        blockArray = blockArray.copy();
                    }
                    if (skyArray != null) {
                        skyArray = skyArray.copy();
                    }

                    // apply offset of 1 for -1 starting index
                    blockLight[i + 1] = blockArray;
                    skyLight[i + 1] = skyArray;
                }

                TickList<Block> blockTickList = chunk.n();

                NBTTagList blockTickListSerialized;
                if (blockTickList instanceof ProtoChunkTickList || blockTickList instanceof TickListChunk) {
                    blockTickListSerialized = null;
                } else {
                    blockTickListSerialized = world.getBlockTickList().a(chunkPos);
                }

                TickList<FluidType> fluidTickList = chunk.o();

                NBTTagList fluidTickListSerialized;
                if (fluidTickList instanceof ProtoChunkTickList || fluidTickList instanceof TickListChunk) {
                    fluidTickListSerialized = null;
                } else {
                    fluidTickListSerialized = world.getFluidTickList().a(chunkPos);
                }

                return new AsyncSaveData(blockLight, skyLight, blockTickListSerialized, fluidTickListSerialized, world.getTime());
            }

        """);
        source.insert("head ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)", """
                return saveChunk(worldserver, ichunkaccess, null);
            }
            public static NBTTagCompound saveChunk(WorldServer worldserver, IChunkAccess ichunkaccess, AsyncSaveData asyncsavedata) {
                // Paper end
        """);
        source.replace("after ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/access z", "before ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/call q", """
                nbttagcompound1.setLong("LastUpdate", asyncsavedata != null ? asyncsavedata.worldTime : worldserver.getTime()); // Paper - async chunk unloading
        """);
        source.replace("ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/i", """
                for (int i = -1; i < 17; ++i) { // Paper - conflict on loop parameter change
                    int finalI = i;
        """);
        source.replace("after ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/call stream", "after ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/right_shift", """
                        return chunksection1 != null && chunksection1.getYPosition() >> 4 == finalI;
        """);
        source.replace("after ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/call orElse", "before ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/conditional_or", """
                    // Paper start - async chunk save for unload
                    NibbleArray nibblearray; // block light
                    NibbleArray nibblearray1; // sky light
                    if (asyncsavedata == null) {
                        nibblearray = lightenginethreaded.a(EnumSkyBlock.BLOCK).a(SectionPosition.a(chunkcoordintpair, i)); /// Paper - diff on method change (see getAsyncSaveData)
                        nibblearray1 = lightenginethreaded.a(EnumSkyBlock.SKY).a(SectionPosition.a(chunkcoordintpair, i)); // Paper - diff on method change (see getAsyncSaveData)
                    } else {
                        nibblearray = asyncsavedata.blockLight[i + 1]; // +1 to offset the -1 starting index
                        nibblearray1 = asyncsavedata.skyLight[i + 1]; // +1 to offset the -1 starting index
                    }
                    // Paper end
        """);
        source.replace("after ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/j", "after ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/use Object", """
                        aint[j] = IRegistry.BIOME.a(abiomebase[j]);
        """);
        source.insert("before ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/call getType", """
                java.util.List<Entity> toUpdate = new java.util.ArrayList<>(); // Paper
        """);
        source.replace("after ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/nbttagcompound3", "before ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/use entity", """
                            // Paper start
                            if ((int)Math.floor(entity.locX) >> 4 != chunk.getPos().x || (int)Math.floor(entity.locZ) >> 4 != chunk.getPos().z) {
                                LogManager.getLogger().warn(entity + " is not in this chunk, skipping save. This a bug fix to a vanilla bug. Do not report this to PaperMC please.");
                                if (asyncsavedata == null) toUpdate.add(entity); // todo fix this broken code, entityJoinedWorld wont work in this case!
                                continue;
                            }
                            if (asyncsavedata == null && entity.dead) { // todo
                                continue;
                            }
                            // Paper end
        """);
        source.insert("tail ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/block [14/27]", """

                    // Paper start - move entities to the correct chunk
                    for (Entity entity : toUpdate) {
                        worldserver.entityJoinedWorld(entity);
                    }
                    // Paper end

        """);
        source.replace("ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/call n", """
                TickList<Block> ticklist = ichunkaccess.n(); // Paper - diff on method change (see getAsyncSaveData)
        """);
        source.replace("head ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/block [21/27]", "tail ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/block [21/27]", """
                    nbttagcompound1.set("TileTicks", ((TickListChunk) ticklist).a(asyncsavedata != null ? asyncsavedata.worldTime : worldserver.getTime())); // Paper - async chunk unloading
                    // Paper start - async chunk save for unload
                } else if (asyncsavedata != null) {
                    nbttagcompound1.set("TileTicks", asyncsavedata.blockTickList);
                    // Paper end
        """);
        source.replace("ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/call getBlockTickList", """
                    nbttagcompound1.set("TileTicks", worldserver.getBlockTickList().a(chunkcoordintpair)); // Paper - diff on method change (see getAsyncSaveData)
        """);
        source.replace("ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/call o", """
                TickList<FluidType> ticklist1 = ichunkaccess.o(); // Paper - diff on method change (see getAsyncSaveData)
        """);
        source.replace("head ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/block [24/27]", "tail ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/block [24/27]", """
                    nbttagcompound1.set("LiquidTicks", ((TickListChunk) ticklist1).a(asyncsavedata != null ? asyncsavedata.worldTime : worldserver.getTime())); // Paper - async chunk unloading
                    // Paper start - async chunk save for unload
                } else if (asyncsavedata != null) {
                    nbttagcompound1.set("LiquidTicks", asyncsavedata.fluidTickList);
                    // Paper end
        """);
        source.replace("ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/call getFluidTickList", """
                    nbttagcompound1.set("LiquidTicks", worldserver.getFluidTickList().a(chunkcoordintpair));  // Paper - diff on method change (see getAsyncSaveData)
        """);
        source.insert("before ChunkRegionLoader/a(NBTTagCompound)", """
            // Paper start
            public static ChunkStatus getStatus(NBTTagCompound compound) {
                if (compound == null) {
                    return null;
                }

                // Note: Copied from below
                return ChunkStatus.getStatus(compound.getCompound("Level").getString("Status"));
            }
            // Paper end

        """);
        source.insert("after ChunkRegionLoader/loadEntities(NBTTagCompound, Chunk)/world", """
                world.timings.chunkLoadLevelTimer.startTiming(); // Spigot
        """);
        source.insert("after ChunkRegionLoader/loadEntities(NBTTagCompound, Chunk)/block [4/7]", """
                world.timings.chunkLoadLevelTimer.stopTiming(); // Paper
        """);
    }
}
