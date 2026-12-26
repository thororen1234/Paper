package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class OldUsersConverter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "before OldUsersConverter/lookupPlayers(MinecraftServer, Collection<String>, ProfileLookupCallback)/if", "after OldUsersConverter/lookupPlayers(MinecraftServer, Collection<String>, ProfileLookupCallback)/use org",
            //?} else {
            /*"before OldUsersConverter/lookupPlayers(MinecraftServer, Collection<String>, ProfileLookupCallback)/if", "after OldUsersConverter/lookupPlayers(MinecraftServer, Collection<String>, ProfileLookupCallback)/parenthesized",
            *///?}
            """
                if (server.usesAuthentication() ||
                    (io.papermc.paper.configuration.GlobalConfiguration.get().proxies.isProxyOnlineMode())) { // Spigot: bungee = online mode, for now.  // Paper - Add setting for proxy online mode status
        """);
        source.insert("head OldUsersConverter/convertPlayers(DedicatedServer)/anonymous/movePlayerFile(File, String, String)/block [3/8]", """
                                    // Paper start
                                    io.papermc.paper.util.StacktraceDeobfuscator.INSTANCE.deobfuscateThrowable(exception);
        """);
        source.insert("tail OldUsersConverter/convertPlayers(DedicatedServer)/anonymous/movePlayerFile(File, String, String)/block [3/8]", """
                                    com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(exception);
                                    // Paper end
        """);
        source.insert("head OldUsersConverter/convertPlayers(DedicatedServer)/anonymous/movePlayerFile(File, String, String)/block [7/8]", """
                                        // Paper start
                                        io.papermc.paper.util.StacktraceDeobfuscator.INSTANCE.deobfuscateThrowable(exception);
        """);
        source.insert("tail OldUsersConverter/convertPlayers(DedicatedServer)/anonymous/movePlayerFile(File, String, String)/block [7/8]", """
                                        com.destroystokyo.paper.exception.ServerInternalException.reportInternalException(exception);
                                        // Paper end
        """);
    }
}
