package io.papermc.paper.transforms.net.minecraft.world.level.chunk.storage;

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
        source.insert("after access SectionPosition", """
        import net.minecraft.nbt.NBTBase;
        """);
        source.insert("after access ChunkProviderServer", """
        import net.minecraft.server.level.EntityPlayer;
        """);
        source.insert("before ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)", """
            // Paper start - guard against serializing mismatching coordinates
            // TODO Note: This needs to be re-checked each update
            public static ChunkCoordIntPair getChunkCoordinate(NBTTagCompound chunkData) {
                NBTTagCompound levelData = chunkData.getCompound("Level");
                return new ChunkCoordIntPair(levelData.getInt("xPos"), levelData.getInt("zPos"));
            }
            // Paper end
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
        """);
        source.insert("after ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/chunkgenerator", """
                // Paper start - Do NOT attempt to load chunks saved with newer versions
                if (nbttagcompound.hasKeyOfType("DataVersion", 99)) {
                    int dataVersion = nbttagcompound.getInt("DataVersion");
                    if (!JUST_CORRUPT_IT && dataVersion > CURRENT_DATA_VERSION) {
                        new RuntimeException("Server attempted to load chunk saved with newer version of minecraft! " + dataVersion + " > " + CURRENT_DATA_VERSION).printStackTrace();
                        System.exit(1);
                    }
                }
                // Paper end
        """);
        source.replace("before ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/nbttagcompound1", "after ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/call getInt", """
                NBTTagCompound nbttagcompound1 = nbttagcompound.getCompound("Level"); // Paper - diff on change, see ChunkRegionLoader#getChunkCoordinate
                ChunkCoordIntPair chunkcoordintpair1 = new ChunkCoordIntPair(nbttagcompound1.getInt("xPos"), nbttagcompound1.getInt("zPos")); // Paper - diff on change, see ChunkRegionLoader#getChunkCoordinate
        """);
        source.replace("head ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/block [5/35]", "tail ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/block [5/35]", """
                    tasksToExecuteOnMain.add(() -> { // Paper - delay this task since we're executing off-main
                        lightengine.b(chunkcoordintpair, true);
                    }); // Paper - delay this task since we're executing off-main
        """);
        source.replace("ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/left_shift", """
                        ChunkSection chunksection = new ChunkSection(b0 << 4, null, worldserver, false); // Paper - Anti-Xray - Add parameters
        """);
        source.replace("ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/use villageplace", """
                        tasksToExecuteOnMain.add(() -> { // Paper - delay this task since we're executing off-main
                            villageplace.a(chunkcoordintpair, chunksection);
                        }); // Paper - delay this task since we're executing off-main
        """);
        source.replace("head ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/block [10/35]", "tail ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/block [10/35]", """
                            // Paper start - delay this task since we're executing off-main
                            NibbleArray blockLight = new NibbleArray(nbttagcompound2.getByteArray("BlockLight"));
                            tasksToExecuteOnMain.add(() -> {
                                lightengine.a(EnumSkyBlock.BLOCK, SectionPosition.a(chunkcoordintpair, b0), blockLight, true);
                            });
                            // Paper end - delay this task since we're executing off-main
        """);
        source.replace("after ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/use flag2", "after ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/access SKY", """
                            // Paper start - delay this task since we're executing off-main
                            NibbleArray skyLight = new NibbleArray(nbttagcompound2.getByteArray("SkyLight"));
                            tasksToExecuteOnMain.add(() -> {
                                lightengine.a(EnumSkyBlock.SKY, SectionPosition.a(chunkcoordintpair, b0), skyLight, true);
                            });
                            // Paper end - delay this task since we're executing off-main
        """);
        source.replace("after ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/assignment [2/19]", "after ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/assignment [3/19]", """
                        function = (block) -> IRegistry.BLOCK.getKey((Block) block); // CraftBukkit - decompile error
        """);
        source.replace("after ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/assignment [7/19]", "after ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/assignment [8/19]", """
                        function = (fluid) -> IRegistry.FLUID.getKey((FluidType) fluid); // CraftBukkit - decompile error
        """);
        source.replace("before ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/chunk", "after ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/new Chunk", """
                    object = new Chunk(worldserver.getMinecraftWorld(), chunkcoordintpair, biomestorage, chunkconverter, (TickList) object1, (TickList) object2, j, achunksection, // Paper start - fix massive nbt memory leak due to lambda. move lambda into a container method to not leak scope. Only clone needed NBT keys.
                        createLoadEntitiesConsumer(new SafeNBTCopy(nbttagcompound1, "TileEntities", "Entities", "ChunkBukkitValues")) // Paper - move CB Chunk PDC into here
                    );// Paper end
        """);
        source.replace("ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/protochunk", """
                    ProtoChunk protochunk = new ProtoChunk(chunkcoordintpair, chunkconverter, achunksection, protochunkticklist, protochunkticklist1, worldserver); // Paper - Anti-Xray - Add parameter
        """);
        source.replace("ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/new ProtoChunkExtension", """
                    return new InProgressChunkHolder(new ProtoChunkExtension((Chunk) object), tasksToExecuteOnMain); // Paper - Async chunk loading
        """);
        source.replace("before ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/return [4/4]", "tail ChunkRegionLoader/loadChunk(WorldServer, DefinedStructureManager, VillagePlace, ChunkCoordIntPair, NBTTagCompound)/block [30/35]", """
                    return new InProgressChunkHolder(protochunk1, tasksToExecuteOnMain); // Paper - Async chunk loading
                }
            }
            // Paper start

            /**
             * This wrapper will error out if any key is accessed that wasn't copied so we can catch it easy on an update
             */
            private static class SafeNBTCopy extends NBTTagCompound {
                private final java.util.Set<String> keys = new java.util.HashSet<String>();
                public SafeNBTCopy(NBTTagCompound base, String... keys) {
                    for (String key : keys) {
                        this.keys.add(key);
                        final NBTBase nbtBase = base.get(key);
                        if (nbtBase != null) {
                            this.set(key, nbtBase);
                        }
                    }
                }

                @Override
                public boolean hasKey(String s) {
                    if (super.hasKey(s)) {
                        return true;
                    } else if (keys.contains(s)) {
                        return false;
                    }
                    throw new IllegalStateException("Missing Key " + s + " in SafeNBTCopy");
                }

                @Override
                public boolean hasKeyOfType(String s, int i) {
                    return hasKey(s) && super.hasKeyOfType(s, i);
                }
            }
            private static java.util.function.Consumer<Chunk> createLoadEntitiesConsumer(NBTTagCompound nbt) {
                return (chunk) -> {
                    loadEntities(nbt, chunk);
                    // CraftBukkit start - load chunk persistent data from nbt
                    NBTBase persistentBase = nbt.get("ChunkBukkitValues");
                    if (persistentBase instanceof NBTTagCompound) {
                        chunk.persistentDataContainer.putAll((NBTTagCompound) persistentBase);
                    }
                    // CraftBukkit end
                };
            }
            // Paper end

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
        """);
        source.insert("before ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)", """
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
        source.replace("ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/call getTime", """
                nbttagcompound1.setLong("LastUpdate", asyncsavedata != null ? asyncsavedata.worldTime : worldserver.getTime()); // Paper - async chunk unloading
        """);
        source.replace("ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/i", """
                for (int i = -1; i < 17; ++i) { // Paper - conflict on loop parameter change
                    int finalI = i; // CraftBukkit - decompile errors
        """);
        source.replace("after ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/call stream", "after ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/right_shift", """
                        return chunksection1 != null && chunksection1.getYPosition() >> 4 == finalI; // CraftBukkit - decompile errors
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
        source.replace("head ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/block [7/27]", "tail ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/block [7/27]", """
                            nbttagcompound2.setByteArray("BlockLight", nibblearray.asBytesPoolSafe().clone()); // Paper
        """);
        source.replace("head ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/block [8/27]", "tail ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/block [8/27]", """
                            nbttagcompound2.setByteArray("SkyLight", nibblearray1.asBytesPoolSafe().clone()); // Paper
        """);
        source.insert("before ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/call getType", """
                java.util.List<Entity> toUpdate = new java.util.ArrayList<>(); // Paper
        """);
        source.insert("before ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/call d [2/4]", """
                    // CraftBukkit start - store chunk persistent data in nbt
                    if (!chunk.persistentDataContainer.isEmpty()) {
                        nbttagcompound1.set("ChunkBukkitValues", chunk.persistentDataContainer.toTagCompound());
                    }
                    // CraftBukkit end

        """);
        source.insert("before ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/j", """
                    // Paper start
                    final Map<EntityTypes<?>, Integer> savedEntityCounts = Maps.newHashMap();
        """);
        source.insert("after ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/entity", """
                            final EntityTypes<?> entityType = entity.getEntityType();
                            final int saveLimit = worldserver.paperConfig.entityPerChunkSaveLimits.getOrDefault(entityType, -1);
                            if (saveLimit > -1) {
                                if (savedEntityCounts.getOrDefault(entityType, 0) >= saveLimit) {
                                    continue;
                                }
                                savedEntityCounts.merge(entityType, 1, Integer::sum);
                            }
                            // Paper end
        """);
        source.replace("after ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/nbttagcompound4", "before ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/use entity", """
                            // Paper start
                            if (asyncsavedata == null && !entity.dead && (int) Math.floor(entity.locX()) >> 4 != chunk.getPos().x || (int) Math.floor(entity.locZ()) >> 4 != chunk.getPos().z) {
                                toUpdate.add(entity);
                                continue;
                            }
                            if (entity.dead || hasPlayerPassenger(entity)) {
                                continue;
                            }
                            // Paper end
        """);
        source.insert("tail ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/block [13/27]", """

                    // Paper start - move entities to the correct chunk
                    for (Entity entity : toUpdate) {
                        worldserver.chunkCheck(entity);
                    }
                    // Paper end

        """);
        source.replace("ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/call n", """
                TickList<Block> ticklist = ichunkaccess.n(); // Paper - diff on method change (see getAsyncSaveData)
        """);
        source.insert("tail ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/block [21/27]", """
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
        source.insert("tail ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/block [24/27]", """
                    // Paper start - async chunk save for unload
                } else if (asyncsavedata != null) {
                    nbttagcompound1.set("LiquidTicks", asyncsavedata.fluidTickList);
                    // Paper end
        """);
        source.replace("ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)/call getFluidTickList", """
                    nbttagcompound1.set("LiquidTicks", worldserver.getFluidTickList().a(chunkcoordintpair)); // Paper - diff on method change (see getAsyncSaveData)
        """);
        source.insert("after ChunkRegionLoader/saveChunk(WorldServer, IChunkAccess)", """
            // Paper start - this is saved with the player
            private static boolean hasPlayerPassenger(Entity entity) {
                for (Entity passenger : entity.passengers) {
                    if (passenger instanceof EntityPlayer) {
                        return true;
                    }
                    if (hasPlayerPassenger(passenger)) {
                        return true;
                    }
                }
                return false;
            }
            // Paper end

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
        source.insert("before ChunkRegionLoader/loadEntities(NBTTagCompound, Chunk)/i", """
                // Paper start
                final Map<EntityTypes<?>, Integer> loadedEntityCounts = Maps.newHashMap();
        """);
        source.insert("after ChunkRegionLoader/loadEntities(NBTTagCompound, Chunk)/entity", """
                        final EntityTypes<?> entityType = entity.getEntityType();
                        final int saveLimit = world.paperConfig.entityPerChunkSaveLimits.getOrDefault(entityType, -1);
                        if (saveLimit > -1) {
                            if (loadedEntityCounts.getOrDefault(entityType, 0) >= saveLimit) {
                                return null;
                            }
                            loadedEntityCounts.merge(entityType, 1, Integer::sum);
                        }
                        // Paper end
        """);
        source.replace("after ChunkRegionLoader/loadEntities(NBTTagCompound, Chunk)/block [4/7]", "tail ChunkRegionLoader/loadEntities(NBTTagCompound, Chunk)", "");
    }
}
