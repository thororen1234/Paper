package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundLightUpdatePacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access List", """
        import io.netty.channel.ChannelFuture; // Paper
        """);
        source.insert("after access Packet", """
        import net.minecraft.server.MCUtil;
        import net.minecraft.server.level.ServerPlayer;
        """);
        source.insert("after ClientboundLightUpdatePacket/trustEdges", """
            // Paper start
            java.lang.Runnable cleaner1;
            java.lang.Runnable cleaner2;
            java.util.concurrent.atomic.AtomicInteger remainingSends = new java.util.concurrent.atomic.AtomicInteger(0);

            @Override
            public void onPacketDispatch(ServerPlayer player) {
                // Paper - rewrite light engine
            }

            @Override
            public void onPacketDispatchFinish(ServerPlayer player, ChannelFuture future) {
                // Paper - rewrite light engine
            }

            @Override
            public boolean hasFinishListener() {
                return false; // Paper - rewrite light engine
            }

            // Paper end
        """);
        source.replace("after ClientboundLightUpdatePacket/<init>(ChunkPos, LevelLightEngine, BitSet, BitSet, boolean)/assignment [7/9]", "after ClientboundLightUpdatePacket/<init>(ChunkPos, LevelLightEngine, BitSet, BitSet, boolean)/assignment [9/9]", """
                this.skyUpdates = Lists.newArrayList();// Paper - rewrite light engine
                this.blockUpdates = Lists.newArrayList();// Paper - rewrite light engine
        """);
        source.replace("ClientboundLightUpdatePacket/prepareSectionData(ChunkPos, LevelLightEngine, LightLayer, int, BitSet, BitSet, List<byte[]>)/call add", """
                        list.add((byte[])dataLayer.getDataRaw()); // Paper // Paper - rewrite light engine - data is already cloned, don't do it again
        """);
    }
}
