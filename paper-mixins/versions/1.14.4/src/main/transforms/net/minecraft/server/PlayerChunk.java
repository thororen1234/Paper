package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PlayerChunk/n", "after PlayerChunk/location", """
            final ChunkCoordIntPair location; // Paper - private -> package
        """);
        source.replace("PlayerChunk/<init>(ChunkCoordIntPair, int, LightEngine, PlayerChunk.c, PlayerChunk.d)/type_cast", """
                this.chunkSave = CompletableFuture.completedFuture(null); // CraftBukkit - decompile error
        """);
        source.insert("after PlayerChunk/<init>(ChunkCoordIntPair, int, LightEngine, PlayerChunk.c, PlayerChunk.d)", """

            // CraftBukkit start
            public Chunk getFullChunk() {
                if (!getChunkState(this.oldTicketLevel).isAtLeast(PlayerChunk.State.BORDER)) return null; // note: using oldTicketLevel for isLoaded checks
                CompletableFuture<Either<IChunkAccess, PlayerChunk.Failure>> statusFuture = this.getStatusFutureUnchecked(ChunkStatus.FULL);
                Either<IChunkAccess, PlayerChunk.Failure> either = (Either<IChunkAccess, PlayerChunk.Failure>) statusFuture.getNow(null);
                return either == null ? null : (Chunk) either.left().orElse(null);
            }
            // CraftBukkit end
            // Paper start - "real" get full chunk immediately
            public Chunk getFullChunkIfCached() {
                // Note: Copied from above without ticket level check
                CompletableFuture<Either<IChunkAccess, PlayerChunk.Failure>> statusFuture = this.getStatusFutureUnchecked(ChunkStatus.FULL);
                Either<IChunkAccess, PlayerChunk.Failure> either = (Either<IChunkAccess, PlayerChunk.Failure>) statusFuture.getNow(null);
                return either == null ? null : (Chunk) either.left().orElse(null);
            }

            public IChunkAccess getAvailableChunkNow() {
                // TODO can we just getStatusFuture(EMPTY)?
                for (ChunkStatus curr = ChunkStatus.FULL, next = curr.getPreviousStatus(); curr != next; curr = next, next = next.getPreviousStatus()) {
                    CompletableFuture<Either<IChunkAccess, PlayerChunk.Failure>> future = this.getStatusFutureUnchecked(curr);
                    Either<IChunkAccess, PlayerChunk.Failure> either = future.getNow(null);
                    if (either == null || !either.left().isPresent()) {
                        continue;
                    }
                    return either.left().get();
                }
                return null;
            }
            // Paper end
        """);
        source.replace("after PlayerChunk/getChunk()/call a", "after PlayerChunk/getChunk()/either", """
                Either<Chunk, PlayerChunk.Failure> either = (Either) completablefuture.getNow(null); // CraftBukkit - decompile error
        """);
        source.replace("before PlayerChunk/getChunk()/return", "tail PlayerChunk/getChunk()", """
                return either == null ? null : (Chunk) either.left().orElse(null); // CraftBukkit - decompile error
        """);
        source.insert("head PlayerChunk/a(Chunk)/block [3/11]", """
                        // Paper start - Anti-Xray - Load nearby chunks if necessary
                        if (!chunk.world.chunkPacketBlockController.onChunkPacketCreate(chunk, '\\uffff', false)) {
                            return;
                        }
                        // Paper end
        """);
        source.replace("PlayerChunk/a(Chunk)/new PacketPlayOutMapChunk", """
                        this.a(new PacketPlayOutMapChunk(chunk, this.r, true), false); // Paper - Anti-Xray
        """);
        source.replace("PlayerChunk/a(ChunkStatus, PlayerChunkMap)/either", """
                    Either<IChunkAccess, PlayerChunk.Failure> either = (Either) completablefuture.getNow(null); // CraftBukkit - decompile error
        """);
        source.replace("after PlayerChunk/a(PlayerChunkMap)/flag", "after PlayerChunk/a(PlayerChunkMap)/flag1", """
                boolean flag1 = this.ticketLevel <= PlayerChunkMap.GOLDEN_TICKET; // Paper - diff on change: (flag1 = new ticket level is in loadable range)
        """);
        source.insert("after PlayerChunk/a(PlayerChunkMap)/playerchunk_state1", """
                // CraftBukkit start
                // ChunkUnloadEvent: Called before the chunk is unloaded: isChunkLoaded is still true and chunk can still be modified by plugins.
                if (playerchunk_state.isAtLeast(PlayerChunk.State.BORDER) && !playerchunk_state1.isAtLeast(PlayerChunk.State.BORDER)) {
                    this.getStatusFutureUnchecked(ChunkStatus.FULL).thenAcceptAsync((either) -> {
                        either.ifLeft((chunkAccess) -> {
                            Chunk chunk = (Chunk) chunkAccess;
                            // Minecraft will apply the chunks tick lists to the world once the chunk got loaded, and then store the tick
                            // lists again inside the chunk once the chunk becomes inaccessible and set the chunk's needsSaving flag.
                            // These actions may however happen deferred, so we manually set the needsSaving flag already here.
                            chunk.setNeedsSaving(true);
                            chunk.unloadCallback();
                        });
                    }, playerchunkmap.callbackExecutor);

                    // Run callback right away if the future was already done
                    playerchunkmap.callbackExecutor.run();
                }
                // CraftBukkit end
        """);
        source.insert("after PlayerChunk/a(PlayerChunkMap)/either", """

                    // Paper start
                    if (!flag1) {
                        playerchunkmap.world.asyncChunkTaskManager.cancelChunkLoad(this.location.x, this.location.z);
                    }
                    // Paper end
        """);
        source.replace("PlayerChunk/a(PlayerChunkMap)/either1", """
                    this.a(((CompletableFuture<Either<Chunk, PlayerChunk.Failure>>) completablefuture).thenApply((either1) -> { // CraftBukkit - decompile error
        """);
        source.insert("tail PlayerChunk/a(PlayerChunkMap)", """
                // CraftBukkit start
                // ChunkLoadEvent: Called after the chunk is loaded: isChunkLoaded returns true and chunk is ready to be modified by plugins.
                if (!playerchunk_state.isAtLeast(PlayerChunk.State.BORDER) && playerchunk_state1.isAtLeast(PlayerChunk.State.BORDER)) {
                    this.getStatusFutureUnchecked(ChunkStatus.FULL).thenAcceptAsync((either) -> {
                        either.ifLeft((chunkAccess) -> {
                            Chunk chunk = (Chunk) chunkAccess;
                            chunk.loadCallback();
                        });
                    }, playerchunkmap.callbackExecutor);

                    // Run callback right away if the future was already done
                    playerchunkmap.callbackExecutor.run();
                }
                // CraftBukkit end
        """);
    }
}
