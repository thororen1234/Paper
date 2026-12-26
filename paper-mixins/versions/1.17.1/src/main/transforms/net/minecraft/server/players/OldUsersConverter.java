package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class OldUsersConverter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Lists", """
        import com.destroystokyo.paper.exception.ServerInternalException;
        """);
        source.replace("before OldUsersConverter/lookupPlayers(MinecraftServer, Collection<String>, ProfileLookupCallback)/if", "after OldUsersConverter/lookupPlayers(MinecraftServer, Collection<String>, ProfileLookupCallback)/parenthesized", """
                if (server.usesAuthentication()
                        || (com.destroystokyo.paper.PaperConfig.isProxyOnlineMode())) { // Spigot: bungee = online mode, for now.  // Paper - Handle via setting
        """);
        source.replace("head OldUsersConverter/convertPlayers(DedicatedServer)/anonymous/movePlayerFile(File, String, String)", "after OldUsersConverter/convertPlayers(DedicatedServer)/anonymous/movePlayerFile(File, String, String)/file5", """
                                File file5 = new File(file, fileName + ".dat"); // Paper - diff on change
        """);
        source.replace("OldUsersConverter/convertPlayers(DedicatedServer)/anonymous/movePlayerFile(File, String, String)/assignment", """
                                    root = NbtIo.readCompressed(new java.io.FileInputStream(file5)); // Paper - diff on change
        """);
        source.insert("tail OldUsersConverter/convertPlayers(DedicatedServer)/anonymous/movePlayerFile(File, String, String)/block [3/8]", """
                                    ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.replace("OldUsersConverter/convertPlayers(DedicatedServer)/anonymous/movePlayerFile(File, String, String)/call writeCompressed", """
                                        NbtIo.writeCompressed(root, new java.io.FileOutputStream(file5)); // Paper - write to correct path (diff on change)
        """);
        source.insert("tail OldUsersConverter/convertPlayers(DedicatedServer)/anonymous/movePlayerFile(File, String, String)/block [7/8]", """
                                        ServerInternalException.reportInternalException(exception); // Paper
        """);
    }
}
