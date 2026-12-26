package io.papermc.paper.transforms.net.minecraft.world.ticks;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelChunkTicks implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("LevelChunkTicks/type_parameter", """
        public class LevelChunkTicks<T> implements TickContainerAccess<T>, SerializableTickContainer<T>, ca.spottedleaf.moonrise.patches.chunk_system.ticks.ChunkSystemLevelChunkTicks { // Paper - rewrite chunk system
        """);
        source.insert("before LevelChunkTicks/<init>()", """
            // Paper start - rewrite chunk system
            /*
             * Since ticks are saved using relative delays, we need to consider the entire tick list dirty when there are scheduled ticks
             * and the last saved tick is not equal to the current tick
             */
            /*
             * In general, it would be nice to be able to "re-pack" ticks once the chunk becomes non-ticking again, but that is a
             * bit out of scope for the chunk system
             */

            private boolean dirty;
            private long lastSaved = Long.MIN_VALUE;

            @Override
            public final boolean moonrise$isDirty(final long tick) {
                return this.dirty || (!this.tickQueue.isEmpty() && tick != this.lastSaved);
            }

            @Override
            public final void moonrise$clearDirty() {
                this.dirty = false;
            }
            // Paper end - rewrite chunk system

        """);
        source.replace("LevelChunkTicks/poll()/call remove", "            this.ticksPerPosition.remove(result); this.dirty = true; // Paper - rewrite chunk system\n");
        source.replace("LevelChunkTicks/schedule(ScheduledTick<T>)/call scheduleUnchecked", """
                    this.scheduleUnchecked(tick); this.dirty = true; // Paper - rewrite chunk system
        """);
        source.replace("LevelChunkTicks/removeIf(Predicate<ScheduledTick<T>>)/call remove [1/2]", """
                        iterator.remove(); this.dirty = true; // Paper - rewrite chunk system
        """);
        source.insert("before LevelChunkTicks/pack(long)/call size", "        this.lastSaved = currentTick; // Paper - rewrite chunk system\n");
        source.insert("before LevelChunkTicks/unpack(long)/call size", "            this.lastSaved = currentTick; // Paper - rewrite chunk system\n");
    }
}
