package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class OldUsersConverter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("OldUsersConverter/lookupPlayers(MinecraftServer, Collection<String>, ProfileLookupCallback)/call usesAuthentication", """
                if (server.usesAuthentication() ||
                    (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.isProxyOnlineMode())) { // Spigot: bungee = online mode, for now.  // Paper - Add setting for proxy online mode status
        """);
        source.replace("OldUsersConverter/convertUserBanlist(MinecraftServer)/call getName", """
                            LOGGER.warn("Could not load existing file {}", bans.getFile().getName()); // CraftBukkit - don't print stacktrace
        """);
        source.replace("OldUsersConverter/convertIpBanlist(MinecraftServer)/call getName", """
                            LOGGER.warn("Could not load existing file {}", ipBans.getFile().getName()); // CraftBukkit - don't print stacktrace
        """);
        source.replace("OldUsersConverter/convertOpsList(MinecraftServer)/call getName", """
                            LOGGER.warn("Could not load existing file {}", opsList.getFile().getName()); // CraftBukkit - don't print stacktrace
        """);
        source.replace("OldUsersConverter/convertWhiteList(MinecraftServer)/call getName", """
                            LOGGER.warn("Could not load existing file {}", whitelist.getFile().getName()); // CraftBukkit - don't print stacktrace
        """);
        source.insert("before OldUsersConverter/convertPlayers(DedicatedServer)/anonymous/movePlayerFile(File, String, String)/call ensureDirectoryExists", """
                                // CraftBukkit start - Use old file name to seed lastKnownName
                                net.minecraft.nbt.CompoundTag root = null;

                                try {
                                    root = net.minecraft.nbt.NbtIo.readCompressed(new java.io.FileInputStream(oldFileName), net.minecraft.nbt.NbtAccounter.unlimitedHeap());
                                } catch (Exception exception) {
                                    // Paper start
                                    exception.printStackTrace();
                                    com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(exception);
                                    // Paper end
                                }

                                if (root != null) {
                                    if (!root.contains("bukkit")) {
                                        root.put("bukkit", new net.minecraft.nbt.CompoundTag());
                                    }
                                    net.minecraft.nbt.CompoundTag data = root.getCompoundOrEmpty("bukkit");
                                    data.putString("lastKnownName", oldName);

                                    try {
                                        net.minecraft.nbt.NbtIo.writeCompressed(root, new java.io.FileOutputStream(oldFileName));
                                    } catch (Exception exception) {
                                        // Paper start
                                        exception.printStackTrace();
                                        com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(exception);
                                        // Paper end
                                    }
                               }
                                // CraftBukkit end
        """);
    }
}
