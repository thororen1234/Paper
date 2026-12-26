package io.papermc.paper.transforms.net.minecraft.util.thread;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockableEventLoop implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockableEventLoop/executeBlocking(Runnable)", """
            // Paper start
            public void scheduleOnMain(Runnable runnable) {
                // postToMainThread does not work the same as older versions of mc
                // This method is actually used to create a TickTask, which can then be posted onto main
                this.schedule(this.wrapRunnable(runnable));
            }
            // Paper end
        """);
        source.replace("before BlockableEventLoop/isNonRecoverable(Throwable)/conditional_or", "tail BlockableEventLoop/isNonRecoverable(Throwable)", """
                    : exception instanceof OutOfMemoryError || exception instanceof StackOverflowError || exception instanceof ThreadDeath; // Paper
        """);
    }
}
