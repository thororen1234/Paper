package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FileIOThread implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after FileIOThread/b", "after FileIOThread/c", """
            private final List<IAsyncChunkSaver> c = Collections.synchronizedList(Lists.newArrayList()); private List<IAsyncChunkSaver> getThreadedIOQueue() { return c; } // Paper - OBFHELPER
        """);
        source.replace("before FileIOThread/c()/synchronized", "before FileIOThread/c()/call a", """
                    //synchronized (iasyncchunksaver) { // Paper - remove synchronized
        """);
        source.replace("after FileIOThread/c()/call a", "after FileIOThread/c()/synchronized", """
                    //} // Paper
        """);
        source.insert("before FileIOThread/c()/try [1/2]", """
                    if (com.destroystokyo.paper.PaperConfig.enableFileIOThreadSleep) { // Paper
        """);
        source.replace("before FileIOThread/c()/conditional_expression", "before FileIOThread/c()/interruptedexception", """
                        Thread.sleep(this.f ? 0L : 1L); // Paper
        """);
        source.replace("after FileIOThread/c()/use interruptedexception", "after FileIOThread/c()/try [1/2]", """
                    }} // Paper
        """);
        source.replace("before FileIOThread/b()/while_loop", "before FileIOThread/b()/call sleep", """
                while(!this.getThreadedIOQueue().isEmpty()) { // Paper - check actual list size
        """);
    }
}
