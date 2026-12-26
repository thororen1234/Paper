package io.papermc.paper.transforms.net.minecraft.server.network;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EventLoopGroupHolder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EventLoopGroupHolder/type", """
            // Paper start - Unix domain socket support
            private static final EventLoopGroupHolder EPOLL_UNIX_DOMAIN = new EventLoopGroupHolder("Unix Domain Socket", io.netty.channel.epoll.EpollDomainSocketChannel.class, io.netty.channel.epoll.EpollServerDomainSocketChannel.class) {
                @Override
                protected IoHandlerFactory ioHandlerFactory() {
                    return EpollIoHandler.newFactory();
                }
            };
            // Paper end - Unix domain socket support
        """);
        source.insert("before EventLoopGroupHolder/remote(boolean)", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - use variant with address param
        """);
        source.insert("before EventLoopGroupHolder/remote(boolean)/use allowNativeTransport", """
                // Paper start - Unix domain socket support
                return remote(null, allowNativeTransport);
            }
            public static EventLoopGroupHolder remote(final java.net.@Nullable SocketAddress address, final boolean allowNativeTransport) {
                // Paper end - Unix domain socket support
        """);
        source.replace("EventLoopGroupHolder/remote(boolean)/use EPOLL", """
                        // Paper start - Unix domain socket support
                        if (address instanceof io.netty.channel.unix.DomainSocketAddress) {
                            return EPOLL_UNIX_DOMAIN;
                        } else {
                            return EPOLL;
                        }
                        // Paper end - Unix domain socket support
        """);
        source.replace("EventLoopGroupHolder/createThreadFactory()/call build", """
                return new ThreadFactoryBuilder().setNameFormat("Netty " + this.type + " IO #%d").setDaemon(true).setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(net.minecraft.server.MinecraftServer.LOGGER)).build(); // Paper
        """);
    }
}
