package io.papermc.paper.transforms.net.minecraft.server.rcon.thread;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RconClient implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("RconClient/serverInterface", """
            // CraftBukkit start
            private final net.minecraft.server.dedicated.DedicatedServer serverInterface;
            private final net.minecraft.server.rcon.RconConsoleSource rconConsoleSource;
            // CraftBukkit end
        """);
        source.replace("RconClient/<init>(ServerInterface, String, Socket)/use serverInterface", """
                this.serverInterface = (net.minecraft.server.dedicated.DedicatedServer) serverInterface; // CraftBukkit
        """);
        source.insert("after RconClient/<init>(ServerInterface, String, Socket)/use rconPassword", """
                this.rconConsoleSource = new net.minecraft.server.rcon.RconConsoleSource(this.serverInterface, client.getRemoteSocketAddress()); // CraftBukkit
        """);
        source.replace("RconClient/run()/call runCommand", """
                                            this.sendCmdResponse(requestid, this.serverInterface.runCommand(this.rconConsoleSource, command)); // CraftBukkit
        """);
    }
}
