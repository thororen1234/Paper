package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NameReferencingFileConverter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import com.destroystokyo.paper.exception.ServerInternalException;
        """);
        source.replace("before NameReferencingFileConverter/a(MinecraftServer, Collection<String>, ProfileLookupCallback)/if", "after NameReferencingFileConverter/a(MinecraftServer, Collection<String>, ProfileLookupCallback)/parenthesized", """
                if (minecraftserver.getOnlineMode()
                        || (com.destroystokyo.paper.PaperConfig.isProxyOnlineMode())) { // Spigot: bungee = online mode, for now.  // Paper - Handle via setting
        """);
        source.replace("after NameReferencingFileConverter/a(MinecraftServer)/call load", "after NameReferencingFileConverter/a(MinecraftServer)/call getName", """
                        // CraftBukkit start - FileNotFoundException -> IOException, don't print stacktrace
                        } catch (IOException filenotfoundexception) {
                            NameReferencingFileConverter.LOGGER.warn("Could not load existing file {}", gameprofilebanlist.c().getName());
        """);
        source.replace("after NameReferencingFileConverter/b(MinecraftServer)/call load", "after NameReferencingFileConverter/b(MinecraftServer)/call getName", """
                        // CraftBukkit start - FileNotFoundException -> IOException, don't print stacktrace
                        } catch (IOException filenotfoundexception) {
                            NameReferencingFileConverter.LOGGER.warn("Could not load existing file {}", ipbanlist.c().getName());
        """);
        source.replace("after NameReferencingFileConverter/c(MinecraftServer)/call load", "after NameReferencingFileConverter/c(MinecraftServer)/call getName", """
                        // CraftBukkit start - FileNotFoundException -> IOException, don't print stacktrace
                        } catch (IOException filenotfoundexception) {
                            NameReferencingFileConverter.LOGGER.warn("Could not load existing file {}", oplist.c().getName());
        """);
        source.replace("after NameReferencingFileConverter/d(MinecraftServer)/call load", "after NameReferencingFileConverter/d(MinecraftServer)/call getName", """
                        // CraftBukkit start - FileNotFoundException -> IOException, don't print stacktrace
                        } catch (IOException filenotfoundexception) {
                            NameReferencingFileConverter.LOGGER.warn("Could not load existing file {}", whitelist.c().getName());
        """);
        source.insert("after NameReferencingFileConverter/a(DedicatedServer)/anonymous/a(File, String, String)/file6", """

                                // CraftBukkit start - Use old file name to seed lastKnownName
                                NBTTagCompound root = null;

                                try {
                                    root = NBTCompressedStreamTools.a(new java.io.FileInputStream(file5));
                                } catch (Exception exception) {
                                    exception.printStackTrace();
                                    ServerInternalException.reportInternalException(exception); // Paper
                                }

                                if (root != null) {
                                    if (!root.hasKey("bukkit")) {
                                        root.set("bukkit", new NBTTagCompound());
                                    }
                                    NBTTagCompound data = root.getCompound("bukkit");
                                    data.setString("lastKnownName", s2);

                                    try {
                                        NBTCompressedStreamTools.a(root, new java.io.FileOutputStream(file2));
                                    } catch (Exception exception) {
                                        exception.printStackTrace();
                                        ServerInternalException.reportInternalException(exception); // Paper
                                    }
                               }
                                // CraftBukkit end
        """);
        source.replace("after NameReferencingFileConverter/getPlayersFolder(MinecraftServer)/s", "after NameReferencingFileConverter/getPlayersFolder(MinecraftServer)/file", """
                File file = new File(MinecraftServer.getServer().server.getWorldContainer(), s); // CraftBukkit - Respect container setting
        """);
    }
}
