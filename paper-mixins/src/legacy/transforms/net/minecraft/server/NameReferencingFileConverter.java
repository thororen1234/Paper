package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NameReferencingFileConverter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Charsets", """
        import com.destroystokyo.paper.exception.ServerInternalException;
        """);
        source.replace("before NameReferencingFileConverter/a(MinecraftServer, Collection<String>, ProfileLookupCallback)/if", "after NameReferencingFileConverter/a(MinecraftServer, Collection<String>, ProfileLookupCallback)/parenthesized", """
                if (minecraftserver.getOnlineMode()
                        || (org.spigotmc.SpigotConfig.bungee && com.destroystokyo.paper.PaperConfig.bungeeOnlineMode)) { // Spigot: bungee = online mode, for now.  // Paper - Handle via setting
        """);
        source.replace("after NameReferencingFileConverter/a(MinecraftServer)/call load", "after NameReferencingFileConverter/a(MinecraftServer)/new_array", """
                        // CraftBukkit start - FileNotFoundException -> IOException, don't print stacetrace
                        } catch (IOException filenotfoundexception) {
                            NameReferencingFileConverter.e.warn("Could not load existing file {}", new Object[] { gameprofilebanlist.c().getName()});
        """);
        source.replace("after NameReferencingFileConverter/b(MinecraftServer)/call load", "after NameReferencingFileConverter/b(MinecraftServer)/new_array", """
                        // CraftBukkit start - FileNotFoundException -> IOException, don't print stacetrace
                        } catch (IOException filenotfoundexception) {
                            NameReferencingFileConverter.e.warn("Could not load existing file {}", new Object[] { ipbanlist.c().getName()});
        """);
        source.replace("after NameReferencingFileConverter/c(MinecraftServer)/call load", "after NameReferencingFileConverter/c(MinecraftServer)/new_array", """
                        // CraftBukkit start - FileNotFoundException -> IOException, don't print stacetrace
                        } catch (IOException filenotfoundexception) {
                            NameReferencingFileConverter.e.warn("Could not load existing file {}", new Object[] { oplist.c().getName()});
        """);
        source.replace("after NameReferencingFileConverter/d(MinecraftServer)/call load", "after NameReferencingFileConverter/d(MinecraftServer)/new_array", """
                        // CraftBukkit start - FileNotFoundException -> IOException, don't print stacetrace
                        } catch (IOException filenotfoundexception) {
                            NameReferencingFileConverter.e.warn("Could not load existing file {}", new Object[] { whitelist.c().getName()});
        """);
        source.insert("before NameReferencingFileConverter/a(DedicatedServer, PropertyManager)/anonymous/a(File, String, String)/call b", """
                                // CraftBukkit start - Use old file name to seed lastKnownName
                                NBTTagCompound root = null;

                                try {
                                    root = NBTCompressedStreamTools.a(new java.io.FileInputStream(file1));
                                } catch (Exception exception) {
                                    exception.printStackTrace();
                                    ServerInternalException.reportInternalException(exception); // Paper
                                }

                                if (root != null) {
                                    if (!root.hasKey("bukkit")) {
                                        root.set("bukkit", new NBTTagCompound());
                                    }
                                    NBTTagCompound data = root.getCompound("bukkit");
                                    data.setString("lastKnownName", s);

                                    try {
                                        NBTCompressedStreamTools.a(root, new java.io.FileOutputStream(file2));
                                    } catch (Exception exception) {
                                        exception.printStackTrace();
                                        ServerInternalException.reportInternalException(exception); // Paper
                                    }
                               }
                                // CraftBukkit end

        """);
        source.replace("after NameReferencingFileConverter/a(DedicatedServer, PropertyManager)/anonymous/a(GameProfile)/s", "before NameReferencingFileConverter/a(DedicatedServer, PropertyManager)/anonymous/a(GameProfile)/i", """
                                // String[] astring = astring1; // CraftBukkit - decompile error
        """);
        source.replace("after NameReferencingFileConverter/d(PropertyManager)/s", "after NameReferencingFileConverter/d(PropertyManager)/file", """
                File file = new File(MinecraftServer.getServer().server.getWorldContainer(), s); // CraftBukkit - Respect container setting
        """);
    }
}
