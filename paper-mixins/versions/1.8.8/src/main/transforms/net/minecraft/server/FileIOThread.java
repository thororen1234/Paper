package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FileIOThread implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after FileIOThread/a", "after FileIOThread/b", """
            private List<IAsyncChunkSaver> b = Collections.synchronizedList(Lists.<IAsyncChunkSaver>newArrayList());
        """);
        source.insert("before FileIOThread/c()/try [1/2]", """
                    /* // Spigot start - don't sleep in between chunks so we unload faster.
        """);
        source.replace("after FileIOThread/c()/use interruptedexception", "after FileIOThread/c()/try [1/2]", """
                    } */ // Spigot end
        """);
    }
}
