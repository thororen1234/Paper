package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class WorldEdits {

    private WorldEdits() {
    }

    public static void addBukkitState(final Source source) {
        source.replace("before World/<init>(IDataManager, WorldData, WorldProvider, MethodProfiler, boolean)", "head World/<init>(IDataManager, WorldData, WorldProvider, MethodProfiler, boolean)", """
            // CraftBukkit start Added the following
            private final CraftWorld world;
            public boolean pvpMode;
            public boolean keepSpawnInMemory = true;
            public ChunkGenerator generator;

            public boolean captureBlockStates = false;
            public boolean captureTreeGeneration = false;
            public ArrayList<BlockState> capturedBlockStates= new ArrayList<BlockState>(){
                @Override
                public boolean add( BlockState blockState ) {
                    Iterator<BlockState> blockStateIterator = this.iterator();
                    while( blockStateIterator.hasNext() ) {
                        BlockState blockState1 = blockStateIterator.next();
                        if ( blockState1.getLocation().equals( blockState.getLocation() ) ) {
                            return false;
                        }
                    }

                    return super.add( blockState );
                }
            };
            public long ticksPerAnimalSpawns;
            public long ticksPerMonsterSpawns;
            public boolean populating;
            private int tickPosition;
            public final org.spigotmc.SpigotWorldConfig spigotConfig; // Spigot

            public final com.destroystokyo.paper.PaperWorldConfig paperConfig; // Paper

            public final co.aikar.timings.WorldTimingsHandler timings; // Paper
            private boolean guardEntityList; // Spigot
            public static boolean haveWeSilencedAPhysicsCrash;
            public static String blockLocation;
            private org.spigotmc.TickLimiter entityLimiter;
            private org.spigotmc.TickLimiter tileLimiter;
            private int tileTickPosition;
            public final Map<Explosion.CacheKey, Float> explosionDensityCache = new HashMap<>(); // Paper - Optimize explosions

            public CraftWorld getWorld() {
                return this.world;
            }

            public CraftServer getServer() {
                return (CraftServer) Bukkit.getServer();
            }

            // Paper start
            public Chunk getChunkIfLoaded(BlockPosition blockposition) {
                return this.chunkProvider.getLoadedChunkAt(blockposition.getX() >> 4, blockposition.getZ() >> 4);
            }
            // Paper end

            public Chunk getChunkIfLoaded(int x, int z) {
                return ((ChunkProviderServer) this.chunkProvider).getChunkIfLoaded(x, z);
            }

            protected World(IDataManager idatamanager, WorldData worlddata, WorldProvider worldprovider, MethodProfiler methodprofiler, boolean flag, ChunkGenerator gen, org.bukkit.World.Environment env) {
                this.spigotConfig = new org.spigotmc.SpigotWorldConfig( worlddata.getName() ); // Spigot
                this.paperConfig = new com.destroystokyo.paper.PaperWorldConfig(worlddata.getName(), this.spigotConfig); // Paper
                this.generator = gen;
                this.world = new CraftWorld((WorldServer) this, gen, env);
                this.ticksPerAnimalSpawns = this.getServer().getTicksPerAnimalSpawns(); // CraftBukkit
                this.ticksPerMonsterSpawns = this.getServer().getTicksPerMonsterSpawns(); // CraftBukkit
                // CraftBukkit end
        """);
    }

    public static void attachWorldBorder(final Source source, final String location) {
        source.insert(location, """
                // CraftBukkit start
                getWorldBorder().world = (WorldServer) this;
                // From PlayerList.setPlayerFileData
                getWorldBorder().a(new IWorldBorderListener() {
                    public void a(WorldBorder worldborder, double d0) {
                        getServer().getHandle().sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_SIZE), worldborder.world);
                    }

                    public void a(WorldBorder worldborder, double d0, double d1, long i) {
                        getServer().getHandle().sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.LERP_SIZE), worldborder.world);
                    }

                    public void a(WorldBorder worldborder, double d0, double d1) {
                        getServer().getHandle().sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_CENTER), worldborder.world);
                    }

                    public void a(WorldBorder worldborder, int i) {
                        getServer().getHandle().sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_WARNING_TIME), worldborder.world);
                    }

                    public void b(WorldBorder worldborder, int i) {
                        getServer().getHandle().sendAll(new PacketPlayOutWorldBorder(worldborder, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_WARNING_BLOCKS), worldborder.world);
                    }

                    public void b(WorldBorder worldborder, double d0) {}

                    public void c(WorldBorder worldborder, double d0) {}
                });
                this.getServer().addWorld(this.world);
                // CraftBukkit end
                timings = new co.aikar.timings.WorldTimingsHandler(this); // Paper - code below can generate new world and access timings
                this.keepSpawnInMemory = this.paperConfig.keepSpawnInMemory; // Paper
                        this.entityLimiter = new org.spigotmc.TickLimiter(spigotConfig.entityMaxTickTime);
                this.tileLimiter = new org.spigotmc.TickLimiter(spigotConfig.tileMaxTickTime);
        """);
    }

    public static void checkLightThreshold(final Source source) {
        source.insert("before World/getLightLevel(BlockPosition)", """
            // Paper start - test if meets light level, return faster
            // logic copied from below
            public boolean isLightLevel(BlockPosition blockposition, int level) {
                if (blockposition.isValidLocation()) {
                    if (this.getType(blockposition).f()) {
                        if (this.c(blockposition.up(), false) >= level) {
                            return true;
                        }
                        if (this.c(blockposition.east(), false) >= level) {
                            return true;
                        }
                        if (this.c(blockposition.west(), false) >= level) {
                            return true;
                        }
                        if (this.c(blockposition.south(), false) >= level) {
                            return true;
                        }
                        if (this.c(blockposition.north(), false) >= level) {
                            return true;
                        }
                        return false;
                    } else {
                        if (blockposition.getY() >= 256) {
                            blockposition = new BlockPosition(blockposition.getX(), 255, blockposition.getZ());
                        }

                        Chunk chunk = this.getChunkAtWorldCoords(blockposition);
                        return chunk.a(blockposition, this.J) >= level;
                    }
                } else {
                    return true;
                }
            }
            // Paper end

        """);
    }

    public static void checkSleepingPlayers(final Source source) {
        source.insert("head World/everyoneSleeping()", """

            // CraftBukkit start
            // Calls the method that checks to see if players are sleeping
            // Called by CraftPlayer.setPermanentSleeping()
            public void checkSleepStatus() {
                if (!this.isClientSide) {
                    this.everyoneSleeping();
                }
            }
            // CraftBukkit end
        """);
    }

    public static void guardEntityList(final Source source) {
        source.replace("after World/d", "after World/tileEntityList", """
            // Spigot start - guard entity list from removals
            public final List<Entity> entityList = new java.util.ArrayList<Entity>()
            {
                @Override
                public Entity remove(int index)
                {
                    guard();
                    return super.remove( index );
                }

                @Override
                public boolean remove(Object o)
                {
                    guard();
                    return super.remove( o );
                }

                private void guard()
                {
                    if ( guardEntityList )
                    {
                        throw new java.util.ConcurrentModificationException();
                    }
                }
            };
            // Spigot end
            protected final Set<Entity> f = Sets.newHashSet(); // Paper
            //public final List<TileEntity> tileEntityList = Lists.newArrayList(); // Paper - remove unused list
        """);
    }

    public static void tickTileEntities(final Source source, final String start, final String end) {
        source.replace(start, end, """
                // Spigot start
                // Iterator iterator = this.tileEntityListTick.iterator();
                int tilesThisCycle = 0;
                for (tileTickPosition = 0; tileTickPosition < tileEntityListTick.size(); tileTickPosition++) { // Paper - Disable tick limiters
                    tileTickPosition = (tileTickPosition < tileEntityListTick.size()) ? tileTickPosition : 0;
                    TileEntity tileentity = (TileEntity) this.tileEntityListTick.get(tileTickPosition);
                    // Spigot start
                    if (tileentity == null) {
                        getServer().getLogger().severe("Spigot has detected a null entity and has removed it, preventing a crash");
                        tilesThisCycle--;
                        this.tileEntityListTick.remove(tileTickPosition--);
                        continue;
                    }
                    // Spigot end
        """);
    }
}
