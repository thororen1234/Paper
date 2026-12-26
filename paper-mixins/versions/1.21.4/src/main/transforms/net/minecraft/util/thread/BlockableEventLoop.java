package io.papermc.paper.transforms.net.minecraft.util.thread;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockableEventLoop implements SourceMixin {

    @Override
    public void apply(final Source source) {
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
