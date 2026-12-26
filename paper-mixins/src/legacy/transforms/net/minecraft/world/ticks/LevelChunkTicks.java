package io.papermc.paper.transforms.net.minecraft.world.ticks;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelChunkTicks implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LevelChunkTicks/<init>()", """
            // Paper start - add dirty flag
            private boolean dirty;
            private long lastSaved = Long.MIN_VALUE;

            public boolean isDirty(final long tick) {
                return this.dirty || (!this.tickQueue.isEmpty() && tick != this.lastSaved);
            }

            public void clearDirty() {
                this.dirty = false;
            }
            // Paper end - add dirty flag

        """);
        source.insert("after LevelChunkTicks/poll()/not_equal_to", """
                    this.dirty = true; // Paper - add dirty flag
        """);
        source.insert("after LevelChunkTicks/schedule(ScheduledTick<T>)/call add", """
                    this.dirty = true; // Paper - add dirty flag
        """);
        source.replace("after LevelChunkTicks/removeIf(Predicate<ScheduledTick<T>>)/call test", "before LevelChunkTicks/removeIf(Predicate<ScheduledTick<T>>)/access ticksPerPosition", """
                        iterator.remove(); this.dirty = true; // Paper - add dirty flag
        """);
        source.insert("after LevelChunkTicks/save(long, Function<T, String>)/l", """
                this.lastSaved = l; // Paper - add dirty system to level ticks
        """);
        source.insert("before LevelChunkTicks/unpack(long)/i", """
                    // Paper start - add dirty system to level chunk ticks
                    if (this.tickQueue.isEmpty()) {
                        this.lastSaved = time;
                    }
                    // Paper end - add dirty system to level chunk ticks
        """);
    }
}
