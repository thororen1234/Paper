package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PlayerChunk/i", "after PlayerChunk/done", """
            boolean done; // Paper - package-private
            boolean chunkExists; // Paper
            // Paper start
            PaperAsyncChunkProvider.CancellableChunkRequest chunkRequest;
            private java.util.function.Consumer<Chunk> chunkLoadedConsumer = chunk -> {
                chunkRequest = null;
                PlayerChunk pChunk = PlayerChunk.this;
                pChunk.chunk = chunk;
                markChunkUsed(); // Paper - delay chunk unloads
            };
            private boolean markedHigh = false;
            void checkHighPriority(EntityPlayer player) {
                if (done || markedHigh || chunk != null) {
                    return;
                }
                final double dist = getDistance(player.locX, player.locZ);
                if (dist > 8) {
                    return;
                }
                if (dist >= 3 && getDistance(player, 5) > 3.5) {
                    return;
                }

                markedHigh = true;
                playerChunkMap.getWorld().getChunkProvider().bumpPriority(location);
                if (chunkRequest == null) {
                    requestChunkIfNeeded(PlayerChunkMap.CAN_GEN_CHUNKS.test(player));
                }
            }
            private void requestChunkIfNeeded(boolean flag) {
                if (chunkRequest == null) {
                    chunkRequest = this.playerChunkMap.getWorld().getChunkProvider().requestChunk(this.location.x, this.location.z, flag, markedHigh, chunkLoadedConsumer);
                    this.chunk = chunkRequest.getChunk(); // Paper)
                    markChunkUsed(); // Paper - delay chunk unloads
                }
            }
            private double getDistance(EntityPlayer player, int inFront) {
                final float yaw = MathHelper.normalizeYaw(player.yaw);
                final double x = player.locX + (inFront * Math.cos(Math.toRadians(yaw)));
                final double z = player.locZ + (inFront * Math.sin(Math.toRadians(yaw)));
                return getDistance(x, z);
            }

            private double getDistance(double blockX, double blockZ) {
                final double x = location.x - ((int)Math.floor(blockX) >> 4);
                final double z = location.z - ((int)Math.floor(blockZ) >> 4);
                return Math.sqrt((x * x) + (z * z));
            }
        """);
        source.replace("after PlayerChunk/<init>(PlayerChunkMap, int, int)/call a", "tail PlayerChunk/<init>(PlayerChunkMap, int, int)", """
                this.chunk = chunkproviderserver.getChunkAt(i, j, false, false); // Paper
                this.chunkExists = this.chunk != null || chunkproviderserver.chunkGoingToExists(i, j); // Paper
                markChunkUsed(); // Paper - delay chunk unloads
        """);
        source.insert("after PlayerChunk/<init>(PlayerChunkMap, int, int)", """

            // Paper start
            private void markChunkUsed() {
                if (!chunkHasPlayers && chunkRequest != null) {
                    chunkRequest.cancel();
                    chunkRequest = null;
                }
                if (chunk == null) {
                    return;
                }
                if (chunkHasPlayers) {
                    chunk.scheduledForUnload = null;
                } else if (chunk.scheduledForUnload == null) {
                    chunk.scheduledForUnload = System.currentTimeMillis();
                }
            }
            private boolean chunkHasPlayers = false;
            // Paper end
        """);
        source.insert("after PlayerChunk/a(EntityPlayer)/assignment", """
                        chunkHasPlayers = true; // Paper - delay chunk unloads
                        markChunkUsed(); // Paper - delay chunk unloads
        """);
        source.replace("after PlayerChunk/a(EntityPlayer)/call sendChunk", "after PlayerChunk/a(EntityPlayer)/if [3/3]", """
                    } else checkHighPriority(entityplayer); // Paper
        """);
        source.insert("before PlayerChunk/b(EntityPlayer)/call b", """
                        chunkHasPlayers = false; // Paper - delay chunk unloads
                        markChunkUsed(); // Paper - delay chunk unloads
        """);
        source.replace("PlayerChunk/a(boolean)/assignment", """
                    // Paper start - async chunks
                    requestChunkIfNeeded(flag);
                    // Paper end
        """);
        source.insert("before PlayerChunk/b()", """
            public boolean sendAll() { return b(); } // Paper - OBFHELPER
        """);
        source.insert("tail PlayerChunk/b()/block [4/7]", """
                } else if (!this.chunk.world.chunkPacketBlockController.onChunkPacketCreate(this.chunk, '\\uffff', false)) { // Paper - Anti-Xray - Load nearby chunks if necessary
                    return false; // Paper - Anti-Xray - Wait and try again later
        """);
        source.insert("before PlayerChunk/sendChunk(EntityPlayer)/int_literal", """
                    this.chunk.world.chunkPacketBlockController.onChunkPacketCreate(this.chunk, '\\uffff', true); // Paper - Anti-Xray - Load nearby chunks if necessary
        """);
        source.insert("before PlayerChunk/d()/new PacketPlayOutMapChunk", """
                            // Paper - Anti-Xray - Loading chunks here could cause a ConcurrentModificationException #1104
                            // Paper - Anti-Xray - TODO: Check if this is still the case for 1.13
                            //this.chunk.world.chunkPacketBlockController.onChunkPacketCreate(this.chunk, this.h, true); // Paper - Anti-Xray - Load nearby chunks if necessary
        """);
    }
}
