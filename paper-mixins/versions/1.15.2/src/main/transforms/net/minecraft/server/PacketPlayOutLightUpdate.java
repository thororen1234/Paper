package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutLightUpdate implements SourceMixin {

    @Override
    public void apply(final Source source) {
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
            public void onPacketDispatchFinish(EntityPlayer player, io.netty.channel.ChannelFuture future) {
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
        source.replace("after PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine)/access b", "after PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine)/assignment [4/4]", """
                this.g = Lists.newArrayList();cleaner1 = MCUtil.registerListCleaner(this, this.g, NibbleArray::releaseBytes); // Paper
                this.h = Lists.newArrayList();cleaner2 = MCUtil.registerListCleaner(this, this.h, NibbleArray::releaseBytes); // Paper
        """);
        source.replace("before PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine)/call add [1/2]", "tail PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine)/block [5/8]", """
                            this.g.add(nibblearray.getCloneIfSet()); // Paper
        """);
        source.replace("after PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine)/access d", "tail PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine)/block [8/8]", """
                            this.h.add(nibblearray1.getCloneIfSet()); // Paper
        """);
        source.replace("after PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine, int, int)/use j", "after PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine, int, int)/assignment [6/8]", """
                this.g = Lists.newArrayList();cleaner1 = MCUtil.registerListCleaner(this, this.g, NibbleArray::releaseBytes); // Paper
                this.h = Lists.newArrayList();cleaner2 = MCUtil.registerListCleaner(this, this.h, NibbleArray::releaseBytes); // Paper
        """);
        source.replace("head PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine, int, int)/block [4/10]", "tail PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine, int, int)/block [4/10]", """
                            this.g.add(nibblearray.getCloneIfSet()); // Paper
        """);
        source.replace("head PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine, int, int)/block [8/10]", "tail PacketPlayOutLightUpdate/<init>(ChunkCoordIntPair, LightEngine, int, int)/block [8/10]", """
                            this.h.add(nibblearray.getCloneIfSet()); // Paper
        """);
    }
}
