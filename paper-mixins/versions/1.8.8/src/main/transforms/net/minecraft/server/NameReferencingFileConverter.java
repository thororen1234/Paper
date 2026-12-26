package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NameReferencingFileConverter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """
        import org.bukkit.Bukkit;
        import org.github.paperspigot.event.ServerExceptionEvent;
        import org.github.paperspigot.exception.ServerInternalException;
        """);
        source.replace("before NameReferencingFileConverter/a(MinecraftServer, Collection<String>, ProfileLookupCallback)/if", "after NameReferencingFileConverter/a(MinecraftServer, Collection<String>, ProfileLookupCallback)/parenthesized", """
                if (minecraftserver.getOnlineMode() || org.spigotmc.SpigotConfig.bungee) { // Spigot: bungee = online mode, for now.
        """);
        source.replace("after NameReferencingFileConverter/a(MinecraftServer)/call load", "after NameReferencingFileConverter/a(MinecraftServer)/plus", """
                        // CraftBukkit start - FileNotFoundException -> IOException, don't print stacetrace
                        } catch (IOException filenotfoundexception) {
                            NameReferencingFileConverter.e.warn("Could not load existing file " + gameprofilebanlist.c().getName());
        """);
        source.replace("after NameReferencingFileConverter/b(MinecraftServer)/call load", "after NameReferencingFileConverter/b(MinecraftServer)/plus", """
                        // CraftBukkit start - FileNotFoundException -> IOException, don't print stacetrace
                        } catch (IOException filenotfoundexception) {
                            NameReferencingFileConverter.e.warn("Could not load existing file " + ipbanlist.c().getName());
        """);
        source.replace("after NameReferencingFileConverter/c(MinecraftServer)/call load", "after NameReferencingFileConverter/c(MinecraftServer)/plus", """
                        // CraftBukkit start - FileNotFoundException -> IOException, don't print stacetrace
                        } catch (IOException filenotfoundexception) {
                            NameReferencingFileConverter.e.warn("Could not load existing file " + oplist.c().getName());
        """);
        source.replace("after NameReferencingFileConverter/d(MinecraftServer)/call load", "after NameReferencingFileConverter/d(MinecraftServer)/plus", """
                        // CraftBukkit start - FileNotFoundException -> IOException, don't print stacetrace
                        } catch (IOException filenotfoundexception) {
                            NameReferencingFileConverter.e.warn("Could not load existing file " + whitelist.c().getName());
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
        source.replace("after NameReferencingFileConverter/d(PropertyManager)/s", "after NameReferencingFileConverter/d(PropertyManager)/file", """
                File file = new File(MinecraftServer.getServer().server.getWorldContainer(), s); // CraftBukkit - Respect container setting
        """);
    }
}
