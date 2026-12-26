package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerboundChatPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ServerboundChatPacket/call build", "after ServerboundChatPacket/executors", """
                    new com.google.common.util.concurrent.ThreadFactoryBuilder().setDaemon( true ).setNameFormat( "Async Chat Thread - #%d" ).setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandlerWithName(net.minecraft.server.MinecraftServer.LOGGER)).build() ); // Paper
        """);
        source.replace("before ServerboundChatPacket/handle(ServerGamePacketListener)/call submit", "before ServerboundChatPacket/handle(ServerGamePacketListener)/anonymous", """
                    ServerboundChatPacket.executors.execute( new Runnable() // Paper - Use #execute to propagate exceptions up instead of swallowing them
        """);
    }
}
