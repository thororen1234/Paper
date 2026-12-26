package io.papermc.paper.transforms.net.minecraft.world.level.chunk.status;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkStatus implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ChunkStatus", "head ChunkStatus", """
        public class ChunkStatus implements ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkSystemChunkStatus { // Paper - rewrite chunk system
        """);
        source.insert("before ChunkStatus/<init>(ChunkStatus, EnumSet<Heightmap.Types>, ChunkType)", """
            // Paper start - rewrite chunk system
            private boolean isParallelCapable;
            private boolean emptyLoadTask;
            private int writeRadius;
            private ChunkStatus nextStatus;
            private java.util.concurrent.atomic.AtomicBoolean warnedAboutNoImmediateComplete;

            @Override
            public final boolean moonrise$isParallelCapable() {
                return this.isParallelCapable;
            }

            @Override
            public final void moonrise$setParallelCapable(final boolean value) {
                this.isParallelCapable = value;
            }

            @Override
            public final int moonrise$getWriteRadius() {
                return this.writeRadius;
            }

            @Override
            public final void moonrise$setWriteRadius(final int value) {
                this.writeRadius = value;
            }

            @Override
            public final ChunkStatus moonrise$getNextStatus() {
                return this.nextStatus;
            }

            @Override
            public final boolean moonrise$isEmptyLoadStatus() {
                return this.emptyLoadTask;
            }

            @Override
            public void moonrise$setEmptyLoadStatus(final boolean value) {
                this.emptyLoadTask = value;
            }

            @Override
            public final boolean moonrise$isEmptyGenStatus() {
                return (Object)this == ChunkStatus.EMPTY;
            }

            @Override
            public final java.util.concurrent.atomic.AtomicBoolean moonrise$getWarnedAboutNoImmediateComplete() {
                return this.warnedAboutNoImmediateComplete;
            }
            // Paper end - rewrite chunk system

        """);
        source.insert("head ChunkStatus/<init>(ChunkStatus, EnumSet<Heightmap.Types>, ChunkType)/block",
        //? if >= 1.21.4 {
            """
                // Paper start - rewrite chunk system
                this.isParallelCapable = false;
                this.writeRadius = -1;
                this.nextStatus = (ChunkStatus)(Object)this;
                if (parent != null) {
                    parent.nextStatus = (ChunkStatus)(Object)this;
                }
                this.warnedAboutNoImmediateComplete = new java.util.concurrent.atomic.AtomicBoolean();
                // Paper end - rewrite chunk system
        """);
        //?} else {
        /*    """
                this.isParallelCapable = false;
                this.writeRadius = -1;
                this.nextStatus = (ChunkStatus)(Object)this;
                if (previous != null) {
                    previous.nextStatus = (ChunkStatus)(Object)this;
                }
                this.warnedAboutNoImmediateComplete = new java.util.concurrent.atomic.AtomicBoolean();
        """);
        *///?}
    }
}
