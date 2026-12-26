package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayInChat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head PacketPlayInChat/a(PacketDataSerializer)/block", "tail PacketPlayInChat/a(PacketDataSerializer)", """
                this.a = org.apache.commons.lang3.StringUtils.normalizeSpace(packetdataserializer.e(256)); // CraftBukkit - see PlayerConnection
        """);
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
    }
}
