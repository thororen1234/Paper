package io.papermc.paper.transforms.net.minecraft.world.ticks;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelChunkTicks implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before LevelChunkTicks", "head LevelChunkTicks", """
        public class LevelChunkTicks<T> implements SerializableTickContainer<T>, TickContainerAccess<T>, ca.spottedleaf.moonrise.patches.chunk_system.ticks.ChunkSystemLevelChunkTicks { // Paper - rewrite chunk system
        """);
        source.insert("after LevelChunkTicks/onTickAdded", """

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
        source.replace("after LevelChunkTicks/poll()/not_equal_to", "after LevelChunkTicks/poll()/call remove", """
                    this.ticksPerPosition.remove(scheduledTick); this.dirty = true; // Paper - rewrite chunk system
        """);
        source.replace("after LevelChunkTicks/schedule(ScheduledTick<T>)/call add", "after LevelChunkTicks/schedule(ScheduledTick<T>)/expression_statement", """
                    this.scheduleUnchecked(orderedTick); this.dirty = true; // Paper - rewrite chunk system
        """);
        source.replace("after LevelChunkTicks/removeIf(Predicate<ScheduledTick<T>>)/call test", "before LevelChunkTicks/removeIf(Predicate<ScheduledTick<T>>)/access ticksPerPosition", """
                        iterator.remove(); this.dirty = true; // Paper - rewrite chunk system
        """);
        source.insert("after LevelChunkTicks/save(long, Function<T, String>)/l", """
                this.lastSaved = l; // Paper - rewrite chunk system
        """);
        source.insert("before LevelChunkTicks/unpack(long)/i", """
                    this.lastSaved = time; // Paper - rewrite chunk system
        """);
    }
}
