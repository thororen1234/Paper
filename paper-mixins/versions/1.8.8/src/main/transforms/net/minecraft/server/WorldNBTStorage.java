package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldNBTStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WorldNBTStorage", """
        // CraftBukkit start
        import java.util.UUID;

        import org.bukkit.craftbukkit.entity.CraftPlayer;
        import org.github.paperspigot.exception.ServerInternalException;
        // CraftBukkit end

        """);
        source.insert("after WorldNBTStorage/f", """
            private UUID uuid = null; // CraftBukkit
        """);
        source.replace("WorldNBTStorage/h()/throw", """
                    throw new RuntimeException("Failed to check session lock for world located at " + this.baseDir + ", aborting. Stop the server and delete the session.lock in this world to prevent further issues."); // Spigot
        """);
        source.replace("after WorldNBTStorage/checkSession()/not_equal_to", "tail WorldNBTStorage/checkSession()/block [4/6]", """
                            throw new ExceptionWorldConflict("The save for world located at " + this.baseDir + " is being accessed from another location, aborting");  // Spigot
        """);
        source.replace("after WorldNBTStorage/checkSession()/ioexception", "tail WorldNBTStorage/checkSession()/block [6/6]", """
                    throw new ExceptionWorldConflict("Failed to check session lock for world located at " + this.baseDir + ", aborting. Stop the server and delete the session.lock in this world to prevent further issues."); // Spigot
        """);
        source.insert("after WorldNBTStorage/getWorldData()/use exception", """
                        ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.insert("after WorldNBTStorage/getWorldData()/use exception1", """
                        ServerInternalException.reportInternalException(exception1); // Paper
        """);
        source.insert("after WorldNBTStorage/saveWorldData(WorldData, NBTTagCompound)/call printStackTrace", """
                    ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.insert("after WorldNBTStorage/saveWorldData(WorldData)/call printStackTrace", """
                    ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.insert("after WorldNBTStorage/load(EntityHuman)/file", """
                    // Spigot Start
                    boolean usingWrongFile = false;
                    if ( org.bukkit.Bukkit.getOnlineMode() && !file.exists() ) // PaperSpigot - Check online mode first
                    {
                        file = new File( this.playerDir, UUID.nameUUIDFromBytes( ( "OfflinePlayer:" + entityhuman.getName() ).getBytes( "UTF-8" ) ).toString() + ".dat");
                        if ( file.exists() )
                        {
                            usingWrongFile = true;
                            org.bukkit.Bukkit.getServer().getLogger().warning( "Using offline mode UUID file for player " + entityhuman.getName() + " as it is the only copy we can find." );
                        }
                    }
                    // Spigot End
        """);
        source.insert("before WorldNBTStorage/load(EntityHuman)/catch", """
                    // Spigot Start
                    if ( usingWrongFile )
                    {
                        file.renameTo( new File( file.getPath() + ".offline-read" ) );
                    }
                    // Spigot End
        """);
        source.insert("before WorldNBTStorage/load(EntityHuman)/call f", """
                    // CraftBukkit start
                    if (entityhuman instanceof EntityPlayer) {
                        CraftPlayer player = (CraftPlayer) entityhuman.getBukkitEntity();
                        // Only update first played if it is older than the one we have
                        long modified = new File(this.playerDir, entityhuman.getUniqueID().toString() + ".dat").lastModified();
                        if (modified < player.getFirstPlayed()) {
                            player.setFirstPlayed(modified);
                        }
                    }
                    // CraftBukkit end

        """);
        source.insert("after WorldNBTStorage/load(EntityHuman)", """

            // CraftBukkit start
            public NBTTagCompound getPlayerData(String s) {
                try {
                    File file1 = new File(this.playerDir, s + ".dat");

                    if (file1.exists()) {
                        return NBTCompressedStreamTools.a((InputStream) (new FileInputStream(file1)));
                    }
                } catch (Exception exception) {
                    a.warn("Failed to load player data for " + s);
                }

                return null;
            }
            // CraftBukkit end
        """);
        source.insert("tail WorldNBTStorage", """

            // CraftBukkit start
            public UUID getUUID() {
                if (uuid != null) return uuid;
                File file1 = new File(this.baseDir, "uid.dat");
                if (file1.exists()) {
                    DataInputStream dis = null;
                    try {
                        dis = new DataInputStream(new FileInputStream(file1));
                        return uuid = new UUID(dis.readLong(), dis.readLong());
                    } catch (IOException ex) {
                        a.warn("Failed to read " + file1 + ", generating new random UUID", ex);
                    } finally {
                        if (dis != null) {
                            try {
                                dis.close();
                            } catch (IOException ex) {
                                // NOOP
                            }
                        }
                    }
                }
                uuid = UUID.randomUUID();
                DataOutputStream dos = null;
                try {
                    dos = new DataOutputStream(new FileOutputStream(file1));
                    dos.writeLong(uuid.getMostSignificantBits());
                    dos.writeLong(uuid.getLeastSignificantBits());
                } catch (IOException ex) {
                    a.warn("Failed to write " + file1, ex);
                } finally {
                    if (dos != null) {
                        try {
                            dos.close();
                        } catch (IOException ex) {
                            // NOOP
                        }
                    }
                }
                return uuid;
            }

            public File getPlayerDir() {
                return playerDir;
            }
            // CraftBukkit end
        """);
    }
}
