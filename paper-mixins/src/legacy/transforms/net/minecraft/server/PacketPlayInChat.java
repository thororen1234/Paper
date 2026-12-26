package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayInChat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before PacketPlayInChat/a(PacketListenerPlayIn)", "head PacketPlayInChat/a(PacketListenerPlayIn)", """
            // Spigot Start
            private static final java.util.concurrent.ExecutorService executors = java.util.concurrent.Executors.newCachedThreadPool(
                    new com.google.common.util.concurrent.ThreadFactoryBuilder().setDaemon( true ).setNameFormat( "Async Chat Thread - #%d" ).build() );
            public void a(final PacketListenerPlayIn packetlistenerplayin) {
                if ( !a.startsWith("/") )
                {
                    executors.submit( new Runnable()
                    {

                        @Override
                        public void run()
                        {
                            packetlistenerplayin.a( PacketPlayInChat.this );
                        }
                    } );
                    return;
                }
                // Spigot End
        """);
        //? if < 1.9.4 {
        /*source.replace("after PacketPlayInChat/a()", "tail PacketPlayInChat", "");
        *///?}
    }
}
