package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class DedicatedServerEdits {

    private DedicatedServerEdits() {
    }

    public static void bindUnixSocket(final Source source) {
        source.insert("before DedicatedServer/initServer()/inetaddress", """
                // Paper start - Unix domain socket support
                java.net.SocketAddress bindAddress;
                if (this.getLocalIp().startsWith("unix:")) {
                    if (!io.netty.channel.epoll.Epoll.isAvailable()) {
                        DedicatedServer.LOGGER.error("**** INVALID CONFIGURATION!");
                        DedicatedServer.LOGGER.error("You are trying to use a Unix domain socket but you're not on a supported OS.");
                        return false;
                    } else if (!io.papermc.paper.configuration.GlobalConfiguration.get().proxies.velocity.enabled && !org.spigotmc.SpigotConfig.bungee) {
                        DedicatedServer.LOGGER.error("**** INVALID CONFIGURATION!");
                        DedicatedServer.LOGGER.error("Unix domain sockets require IPs to be forwarded from a proxy.");
                        return false;
                    }
                    bindAddress = new io.netty.channel.unix.DomainSocketAddress(this.getLocalIp().substring("unix:".length()));
                } else {
        """);
    }
}
