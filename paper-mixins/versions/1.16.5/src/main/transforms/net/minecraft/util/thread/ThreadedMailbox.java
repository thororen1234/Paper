package io.papermc.paper.transforms.net.minecraft.util.thread;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThreadedMailbox implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ThreadedMailbox/run()/i", """
                    this.a((int i) -> { // Paper - decompile fix
        """);
        source.replace("before ThreadedMailbox/a(T)", "head ThreadedMailbox/a(T)", """

            public final void queue(T t0) { a(t0); } @Override // Paper - OBFHELPER
        """);
    }
}
