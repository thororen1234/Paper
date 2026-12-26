package io.papermc.paper.transforms.net.minecraft.util.thread;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IAsyncTaskHandler implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after IAsyncTaskHandler/f(Runnable)/call run", "after IAsyncTaskHandler/f(Runnable)/type_cast", """
                    return CompletableFuture.completedFuture(null); // Paper - decompile fix
        """);
        source.insert("before IAsyncTaskHandler/a(R)", """
            // Paper start
            public void scheduleOnMain(Runnable r0) {
                // postToMainThread does not work the same as older versions of mc
                // This method is actually used to create a TickTask, which can then be posted onto main
                this.addTask(this.postToMainThread(r0));
            }
            // Paper end

            public final void addTask(R r0) { a(r0); }; // Paper - OBFHELPER
        """);
        source.replace("before IAsyncTaskHandler/executeAll()", "head IAsyncTaskHandler/executeAll()", """
            public void executeAll() { // Paper - protected -> public
        """);
        source.replace("head IAsyncTaskHandler/executeNext()", "after IAsyncTaskHandler/executeNext()/r0", """
                R r0 = this.d.peek(); // Paper - decompile fix
        """);
        source.replace("IAsyncTaskHandler/executeNext()/call remove", """
                    this.executeTask(this.d.remove()); // Paper - decompile fix
        """);
        source.insert("before IAsyncTaskHandler/executeTask(R)/call bj", """
                    if (exception.getCause() instanceof ThreadDeath) throw exception; // Paper
        """);
    }
}
