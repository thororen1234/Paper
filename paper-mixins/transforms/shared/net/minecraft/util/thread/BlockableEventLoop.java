package io.papermc.paper.transforms.net.minecraft.util.thread;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockableEventLoop implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockableEventLoop/shouldRun(R)", """
            // Paper start
            public final boolean executeAllRecentInternalTasks() {
                final int pending = this.pendingRunnables.size();

                // note: due to possible recursive execution, we may execute more tasks than we want to

                int ran = 0;

                for (int i = 0; i < pending; ++i) {
                    final R run = this.pendingRunnables.poll();
                    if (run == null) {
                        // recursion
                        break;
                    }
                    this.doRunTask(run);
                    ++ran;
                }

                return ran > 0;
            }

            public boolean runTaskIf(final java.util.function.Predicate<? super R> predicate) {
                if (!this.isSameThread()) {
                    throw new IllegalStateException();
                }

                final R run = this.pendingRunnables.peek();
                if (run == null || (predicate != null && !predicate.test(run))) {
                    return false;
                }

                this.pendingRunnables.remove();

                this.doRunTask(run);

                return true;
            }
            // Paper end

        """);
        source.insert("before BlockableEventLoop/schedule(R)", """
            // Paper start
            public void scheduleOnMain(Runnable runnable) {
                // postToMainThread does not work the same as older versions of mc
                // This method is actually used to create a TickTask, which can then be posted onto main
                this.schedule(this.wrapRunnable(runnable));
            }
            // Paper end

        """);
    }
}
