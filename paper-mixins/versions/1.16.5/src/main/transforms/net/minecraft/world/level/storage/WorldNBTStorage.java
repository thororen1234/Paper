package io.papermc.paper.transforms.net.minecraft.world.level.storage;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldNBTStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WorldNBTStorage", """
        // CraftBukkit start
        import java.io.FileInputStream;
        import java.io.InputStream;
        import net.minecraft.server.level.EntityPlayer;
        import org.bukkit.craftbukkit.entity.CraftPlayer;
        // CraftBukkit end

        """);
        source.insert("head WorldNBTStorage/save(EntityHuman)", """
                if (org.spigotmc.SpigotConfig.disablePlayerDataSaving) return; // Spigot
        """);
        source.replace("after WorldNBTStorage/save(EntityHuman)/exception", "after WorldNBTStorage/save(EntityHuman)/call warn", """
                    WorldNBTStorage.LOGGER.error("Failed to save player data for {}", entityhuman.getName(), exception); // Paper
        """);
        source.insert("after WorldNBTStorage/load(EntityHuman)/file", """
                    // Spigot Start
                    boolean usingWrongFile = false;
                    if ( org.bukkit.Bukkit.getOnlineMode() && !file.exists() ) // Paper - Check online mode first
                    {
                        file = new File( this.playerDir, java.util.UUID.nameUUIDFromBytes( ( "OfflinePlayer:" + entityhuman.getName() ).getBytes( "UTF-8" ) ).toString() + ".dat");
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
        source.insert("before WorldNBTStorage/load(EntityHuman)/i", """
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
                    LOGGER.warn("Failed to load player data for " + s);
                }

                return null;
            }
            // CraftBukkit end
        """);
        source.insert("tail WorldNBTStorage", """

            // CraftBukkit start
            public File getPlayerDir() {
                return playerDir;
            }
            // CraftBukkit end
        """);
    }
}
