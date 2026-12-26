package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class OldUsersConverter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access MinecraftServer", """
        import net.minecraft.nbt.CompoundTag;
        import net.minecraft.nbt.NbtAccounter;
        import net.minecraft.nbt.NbtIo;
        """);
        source.replace("before OldUsersConverter/lookupPlayers(MinecraftServer, Collection<String>, ProfileLookupCallback)/if", "after OldUsersConverter/lookupPlayers(MinecraftServer, Collection<String>, ProfileLookupCallback)/parenthesized", """
                if (server.usesAuthentication() ||
                    (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.isProxyOnlineMode())) { // Spigot: bungee = online mode, for now.  // Paper - Add setting for proxy online mode status
        """);
        source.replace("OldUsersConverter/convertUserBanlist(MinecraftServer)/use var6", """
                            LOGGER.warn("Could not load existing file {}", userBanList.getFile().getName()); // CraftBukkit - don't print stacktrace
        """);
        source.replace("OldUsersConverter/convertIpBanlist(MinecraftServer)/use var11", """
                            LOGGER.warn("Could not load existing file {}", ipBanList.getFile().getName()); // CraftBukkit - don't print stacktrace
        """);
        source.replace("OldUsersConverter/convertOpsList(MinecraftServer)/use var6", """
                            LOGGER.warn("Could not load existing file {}", serverOpList.getFile().getName()); // CraftBukkit - don't print stacktrace
        """);
        source.replace("OldUsersConverter/convertWhiteList(MinecraftServer)/use var6", """
                            LOGGER.warn("Could not load existing file {}", userWhiteList.getFile().getName()); // CraftBukkit - don't print stacktrace
        """);
        source.insert("before OldUsersConverter/convertPlayers(DedicatedServer)/anonymous/movePlayerFile(File, String, String)/expression_statement", """
                                // CraftBukkit start - Use old file name to seed lastKnownName
                                CompoundTag root = null;

                                try {
                                    root = NbtIo.readCompressed(new java.io.FileInputStream(file4), NbtAccounter.unlimitedHeap());
                                } catch (Exception exception) {
                                    // Paper start
                                    io.papermc.paper.util.StacktraceDeobfuscator.INSTANCE.deobfuscateThrowable(exception);
                                    exception.printStackTrace();
                                    com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(exception);
                                    // Paper end
                                }

                                if (root != null) {
                                    if (!root.contains("bukkit")) {
                                        root.put("bukkit", new CompoundTag());
                                    }
                                    CompoundTag data = root.getCompound("bukkit");
                                    data.putString("lastKnownName", oldFileName);

                                    try {
                                        NbtIo.writeCompressed(root, new java.io.FileOutputStream(file1));
                                    } catch (Exception exception) {
                                        // Paper start
                                        io.papermc.paper.util.StacktraceDeobfuscator.INSTANCE.deobfuscateThrowable(exception);
                                        exception.printStackTrace();
                                        com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(exception);
                                        // Paper end
                                    }
                               }
                                // CraftBukkit end
        """);
    }
}
