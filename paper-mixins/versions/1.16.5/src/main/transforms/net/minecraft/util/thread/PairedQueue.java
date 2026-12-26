package io.papermc.paper.transforms.net.minecraft.util.thread;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PairedQueue implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PairedQueue/a/a", """
                private final List<Queue<Runnable>> a; private final List<Queue<Runnable>> getQueues() { return this.a; } // Paper - OBFHELPER
        """);
        source.replace("head PairedQueue/a/<init>(int)", "tail PairedQueue/a/<init>(int)", """
                    // Paper start - remove streams
                    this.a = new java.util.ArrayList<>(i); // queues
                    for (int j = 0; j < i; ++j) {
                        this.getQueues().add(Queues.newConcurrentLinkedQueue());
                    }
                    // Paper end - remove streams
        """);
        source.replace("after PairedQueue/a/a()/modifiers", "tail PairedQueue/a/a()/block [3/3]", """
                    // Paper start - remove iterator creation
                    for (int i = 0, len = this.getQueues().size(); i < len; ++i) {
                        Queue<Runnable> queue = this.getQueues().get(i);
                        Runnable ret = queue.poll();
                        if (ret != null) {
                            return ret;
        """);
        source.replace("after PairedQueue/a/a()/if", "tail PairedQueue/a/a()", """
                    }
                    return null;
                    // Paper end - remove iterator creation
        """);
        source.replace("head PairedQueue/a/b()/block", "tail PairedQueue/a/b()", """
                    // Paper start - remove streams
                    // why are we doing streams every time we might want to execute a task?
                    for (int i = 0, len = this.getQueues().size(); i < len; ++i) {
                        Queue<Runnable> queue = this.getQueues().get(i);
                        if (!queue.isEmpty()) {
                            return false;
                        }
                    }
                    return true;
                    // Paper end - remove streams
        """);
    }
}
