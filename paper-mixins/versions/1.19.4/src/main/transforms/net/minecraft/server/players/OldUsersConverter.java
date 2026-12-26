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
                        || (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.isProxyOnlineMode())) { // Spigot: bungee = online mode, for now.  // Paper - Handle via setting
        """);
        source.replace("head OldUsersConverter/convertPlayers(DedicatedServer)/anonymous/movePlayerFile(File, String, String)/block [3/8]", "tail OldUsersConverter/convertPlayers(DedicatedServer)/anonymous/movePlayerFile(File, String, String)/block [3/8]", """
                                    io.papermc.paper.util.TraceUtil.printStackTrace(exception); // Paper
                                    ServerInternalException.reportInternalException(exception); // Paper
        """);
        source.replace("head OldUsersConverter/convertPlayers(DedicatedServer)/anonymous/movePlayerFile(File, String, String)/block [7/8]", "tail OldUsersConverter/convertPlayers(DedicatedServer)/anonymous/movePlayerFile(File, String, String)/block [7/8]", """
                                        io.papermc.paper.util.TraceUtil.printStackTrace(exception); // Paper
                                        ServerInternalException.reportInternalException(exception); // Paper
        """);
    }
}
