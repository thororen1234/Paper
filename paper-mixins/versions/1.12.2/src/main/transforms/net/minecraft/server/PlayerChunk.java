package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """
        // CraftBukkit Start
        import org.bukkit.craftbukkit.chunkio.ChunkIOExecutor;
        // CraftBukkit end
        """);
        source.replace("PlayerChunk/c", """
            public final List<EntityPlayer> c = Lists.newArrayList(); // CraftBukkit - public
        """);
        source.replace("after PlayerChunk/annotation", "after PlayerChunk/chunk", """
            public Chunk chunk; // CraftBukkit - public
        """);
        source.insert("before PlayerChunk/<init>(PlayerChunkMap, int, int)", """
            // CraftBukkit start - add fields
            boolean chunkExists; // Paper
            private boolean loadInProgress = false;
            private Runnable loadedRunnable = new Runnable() {
                public void run() {
                    loadInProgress = false;
                    PlayerChunk.this.chunk = PlayerChunk.this.playerChunkMap.getWorld().getChunkProviderServer().getOrLoadChunkAt(location.x, location.z);
                    markChunkUsed(); // Paper - delay chunk unloads
                }
            };
            // Paper start - delay chunk unloads
            public final void markChunkUsed() {
                if (chunk != null && chunk.scheduledForUnload != null) {
                    chunk.scheduledForUnload = null;
                }
            }
            // Paper end
            // CraftBukkit end

        """);
        source.replace("before PlayerChunk/<init>(PlayerChunkMap, int, int)/call getWorld", "tail PlayerChunk/<init>(PlayerChunkMap, int, int)", """
                // CraftBukkit start
                loadInProgress = true;
                this.chunk = playerchunkmap.getWorld().getChunkProviderServer().getChunkAt(i, j, loadedRunnable, false);
                this.chunkExists = this.chunk != null || ChunkIOExecutor.hasQueuedChunkLoad(playerChunkMap.getWorld(), i, j); // Paper
                markChunkUsed(); // Paper - delay chunk unloads
                // CraftBukkit end
        """);
        source.replace("before PlayerChunk/a(EntityPlayer)", "head PlayerChunk/a(EntityPlayer)", """
            public void a(final EntityPlayer entityplayer) { // CraftBukkit - added final to argument
        """);
        source.insert("after PlayerChunk/a(EntityPlayer)/call add", """
                    // CraftBukkit start - use async chunk io
                    // if (this.done) {
                    //     this.sendChunk(entityplayer);
                    // }
        """);
        source.insert("after PlayerChunk/a(EntityPlayer)/if [3/3]", """
                    // CraftBukkit end
        """);
        source.insert("after PlayerChunk/b(EntityPlayer)/call contains", """
                    // CraftBukkit start - If we haven't loaded yet don't load the chunk just so we can clean it up
                    if (!this.done) {
                        this.c.remove(entityplayer);

                        if (this.c.isEmpty()) {
                            ChunkIOExecutor.dropQueuedChunkLoad(this.playerChunkMap.getWorld(), this.location.x, this.location.z, this.loadedRunnable);
                            this.playerChunkMap.b(this);
                        }

                        return;
                    }
                    // CraftBukkit end
        """);
        source.insert("before PlayerChunk/a(boolean)/use flag", """
                    /* CraftBukkit start
        """);
        source.insert("after PlayerChunk/a(boolean)/if [2/2]", """
                    */
                    if (!loadInProgress) {
                        loadInProgress = true;
                        this.chunk = playerChunkMap.getWorld().getChunkProviderServer().getChunkAt(this.location.x, this.location.z, loadedRunnable, flag);
                        markChunkUsed(); // Paper - delay chunk unloads
                    }
                    // CraftBukkit end
        """);
        source.insert("tail PlayerChunk/b()/block [4/6]", """
                } else if (!this.chunk.world.chunkPacketBlockController.onChunkPacketCreate(this.chunk, '\\uffff', false)) { // Paper - Anti-Xray - Load nearby chunks if necessary
                    return false; // Paper - Anti-Xray - Wait and try again later
        """);
        source.insert("after PlayerChunk/sendChunk(EntityPlayer)/parenthesized", """
                    this.chunk.world.chunkPacketBlockController.onChunkPacketCreate(this.chunk, '\\uffff', true); // Paper - Anti-Xray - Load nearby chunks if necessary
        """);
        source.insert("before PlayerChunk/d()/new PacketPlayOutMapChunk", """
                            // Paper - Anti-Xray - Loading chunks here could cause a ConcurrentModificationException #1104
                            //this.chunk.world.chunkPacketBlockController.onChunkPacketCreate(this.chunk, this.h, true); // Paper - Anti-Xray - Load nearby chunks if necessary
        """);
    }
}
