package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class WorldServerEdits {

    private WorldServerEdits() {
    }

    public static void selectChunkGenerator(final Source source) {
        source.replace("before WorldServer/n()/return", "tail WorldServer/n()", """
                // CraftBukkit start
                org.bukkit.craftbukkit.generator.InternalChunkGenerator gen;

                if (this.generator != null) {
                    gen = new org.bukkit.craftbukkit.generator.CustomChunkGenerator(this, this.getSeed(), this.generator);
                } else if (this.worldProvider instanceof WorldProviderHell) {
                    gen = new org.bukkit.craftbukkit.generator.NetherChunkGenerator(this, this.getSeed());
                } else if (this.worldProvider instanceof WorldProviderTheEnd) {
                    gen = new org.bukkit.craftbukkit.generator.SkyLandsChunkGenerator(this, this.getSeed());
                } else {
                    gen = new org.bukkit.craftbukkit.generator.NormalChunkGenerator(this, this.getSeed());
                }

                return new ChunkProviderServer(this, ichunkloader, new co.aikar.timings.TimedChunkGenerator(this, gen)); // Paper
                // CraftBukkit end
            }

            public List<TileEntity> getTileEntities(int i, int j, int k, int l, int i1, int j1) {
                ArrayList arraylist = Lists.newArrayList();

                // CraftBukkit start - Get tile entities from chunks instead of world
                for (int chunkX = (i >> 4); chunkX <= ((l - 1) >> 4); chunkX++) {
                    for (int chunkZ = (k >> 4); chunkZ <= ((j1 - 1) >> 4); chunkZ++) {
                        Chunk chunk = getChunkAt(chunkX, chunkZ);
                        if (chunk == null) {
                            continue;
                        }
                        for (Object te : chunk.tileEntities.values()) {
                            TileEntity tileentity = (TileEntity) te;
                            if ((tileentity.position.getX() >= i) && (tileentity.position.getY() >= j) && (tileentity.position.getZ() >= k) && (tileentity.position.getX() < l) && (tileentity.position.getY() < i1) && (tileentity.position.getZ() < j1)) {
                                arraylist.add(tileentity);
                            }
                        }
                    }
                }
                /*
                for (int k1 = 0; k1 < this.tileEntityList.size(); ++k1) {
                    TileEntity tileentity = (TileEntity) this.tileEntityList.get(k1);
                    BlockPosition blockposition = tileentity.getPosition();

                    if (blockposition.getX() >= i && blockposition.getY() >= j && blockposition.getZ() >= k && blockposition.getX() < l && blockposition.getY() < i1 && blockposition.getZ() < j1) {
                        arraylist.add(tileentity);
                    }
                }
                */
                // CraftBukkit end

                return arraylist;
        """);
    }

    public static void useCustomGenerator(final Source source) {
        source.insert("before WorldServer/b(WorldSettings)/not_equal_to", """
                    // CraftBukkit start
                    if (this.generator != null) {
                        Random rand = new Random(this.getSeed());
                        org.bukkit.Location spawn = this.generator.getFixedSpawnLocation(((WorldServer) this).getWorld(), rand);

                        if (spawn != null) {
                            if (spawn.getWorld() != ((WorldServer) this).getWorld()) {
                                throw new IllegalStateException("Cannot set spawn point for " + this.worldData.getName() + " to be in another world (" + spawn.getWorld().getName() + ")");
                            } else {
                                this.worldData.setSpawn(new BlockPosition(spawn.getBlockX(), spawn.getBlockY(), spawn.getBlockZ()));
                                this.isLoading = false;
                                return;
                            }
                        }
                    }
                    // CraftBukkit end

        """);
    }

    public static void validateTileEntities(final Source source) {
        source.insert("after WorldServer/b()", """

            // CraftBukkit start
            @Override
            public TileEntity getTileEntity(BlockPosition pos) {
                TileEntity result = super.getTileEntity(pos);
                Block type = getType(pos).getBlock();

                if (type == Blocks.CHEST || type == Blocks.TRAPPED_CHEST) { // Spigot
                    if (!(result instanceof TileEntityChest)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.FURNACE) {
                    if (!(result instanceof TileEntityFurnace)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.DROPPER) {
                    if (!(result instanceof TileEntityDropper)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.DISPENSER) {
                    if (!(result instanceof TileEntityDispenser)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.JUKEBOX) {
                    if (!(result instanceof BlockJukeBox.TileEntityRecordPlayer)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.NOTEBLOCK) {
                    if (!(result instanceof TileEntityNote)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.MOB_SPAWNER) {
                    if (!(result instanceof TileEntityMobSpawner)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if ((type == Blocks.STANDING_SIGN) || (type == Blocks.WALL_SIGN)) {
                    if (!(result instanceof TileEntitySign)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.ENDER_CHEST) {
                    if (!(result instanceof TileEntityEnderChest)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.BREWING_STAND) {
                    if (!(result instanceof TileEntityBrewingStand)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.BEACON) {
                    if (!(result instanceof TileEntityBeacon)) {
                        result = fixTileEntity(pos, type, result);
                    }
                } else if (type == Blocks.HOPPER) {
                    if (!(result instanceof TileEntityHopper)) {
                        result = fixTileEntity(pos, type, result);
                    }
                }

                return result;
            }

            private TileEntity fixTileEntity(BlockPosition pos, Block type, TileEntity found) {
                this.getServer().getLogger().log(Level.SEVERE, "Block at {0},{1},{2} is {3} but has {4}" + ". "
                        + "Bukkit will attempt to fix this, but there may be additional damage that we cannot recover.", new Object[]{pos.getX(), pos.getY(), pos.getZ(), org.bukkit.Material.getMaterial(Block.getId(type)).toString(), found});

                if (type instanceof ITileEntity) {
                    TileEntity replacement = ((ITileEntity) type).a(this, type.toLegacyData(this.getType(pos)));
                    replacement.world = this;
                    this.setTileEntity(pos, replacement);
                    return replacement;
                } else {
                    this.getServer().getLogger().severe("Don't know how to fix for this type... Can't do anything! :(");
                    return found;
                }
            }

            private boolean canSpawn(int x, int z) {
                if (this.generator != null) {
                    return this.generator.canSpawn(this.getWorld(), x, z);
                } else {
                    return this.worldProvider.canSpawn(x, z);
                }
            }
            // CraftBukkit end
        """);
    }
}
