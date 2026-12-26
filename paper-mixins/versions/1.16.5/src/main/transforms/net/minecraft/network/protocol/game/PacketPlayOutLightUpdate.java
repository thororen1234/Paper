package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutLightUpdate implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use com", """
        import io.netty.channel.ChannelFuture; // Paper

        """);
        source.insert("after access Packet", """
        import net.minecraft.server.MCUtil;
        import net.minecraft.server.level.EntityPlayer;
        """);
        source.insert("tail PacketPlayOutLightUpdate/<init>()", """
            // Paper start
            java.lang.Runnable cleaner1;
            java.lang.Runnable cleaner2;
            java.util.concurrent.atomic.AtomicInteger remainingSends = new java.util.concurrent.atomic.AtomicInteger(0);

            @Override
            public void onPacketDispatch(EntityPlayer player) {
                remainingSends.incrementAndGet();
            }

            @Override
            public void onPacketDispatchFinish(EntityPlayer player, ChannelFuture future) {
                if (remainingSends.decrementAndGet() <= 0) {
                    // incase of any race conditions, schedule this delayed
                    MCUtil.scheduleTask(5, () -> {
                        if (remainingSends.get() == 0) {
                            cleaner1.run();
                            cleaner2.run();
                        }
                    }, "Light Packet Release");
                }
            }

            @Override
            public boolean hasFinishListener() {
                return true;
            }

            // Paper end
        """);
        source.replace("after PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine, boolean)/access i", "after PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine, boolean)/assignment [5/5]", """
                this.g = Lists.newArrayList();cleaner1 = MCUtil.registerListCleaner(this, this.g, NibbleArray::releaseBytes); // Paper
                this.h = Lists.newArrayList();cleaner2 = MCUtil.registerListCleaner(this, this.h, NibbleArray::releaseBytes); // Paper
        """);
        source.replace("before PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine, boolean)/call add [1/2]", "tail PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine, boolean)/block [5/8]", """
                            this.g.add(nibblearray.getCloneIfSet()); // Paper
        """);
        source.replace("after PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine, boolean)/access d", "tail PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine, boolean)/block [8/8]", """
                            this.h.add(nibblearray1.getCloneIfSet()); // Paper
        """);
        source.replace("after PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine, int, int, boolean)/use j", "after PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine, int, int, boolean)/assignment [7/9]", """
                this.g = Lists.newArrayList();cleaner1 = MCUtil.registerListCleaner(this, this.g, NibbleArray::releaseBytes); // Paper
                this.h = Lists.newArrayList();cleaner2 = MCUtil.registerListCleaner(this, this.h, NibbleArray::releaseBytes); // Paper
        """);
        source.replace("head PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine, int, int, boolean)/block [4/10]", "tail PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine, int, int, boolean)/block [4/10]", """
                            this.g.add(nibblearray.getCloneIfSet()); // Paper
        """);
        source.replace("head PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine, int, int, boolean)/block [8/10]", "tail PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine, int, int, boolean)/block [8/10]", """
                            this.h.add(nibblearray.getCloneIfSet()); // Paper
        """);
    }
}
