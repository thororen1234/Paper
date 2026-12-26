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
        source.insert("tail OldUsersConverter/convertPlayers(DedicatedServer)/anonymous/movePlayerFile(File, String, String)/block [3/8]", """
                                    ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.insert("tail OldUsersConverter/convertPlayers(DedicatedServer)/anonymous/movePlayerFile(File, String, String)/block [7/8]", """
                                        ServerInternalException.reportInternalException(exception); // Paper
        """);
    }
}
