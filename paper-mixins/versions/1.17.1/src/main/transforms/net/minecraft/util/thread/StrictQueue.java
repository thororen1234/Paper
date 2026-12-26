package io.papermc.paper.transforms.net.minecraft.util.thread;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StrictQueue implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head StrictQueue/FixedPriorityQueue/<init>(int)", "tail StrictQueue/FixedPriorityQueue/<init>(int)", """
                    // Paper start - remove streams
                    this.queueList = new java.util.ArrayList<>(priorityCount); // queues
                    for (int j = 0; j < priorityCount; ++j) {
                        this.queueList.add(Queues.newConcurrentLinkedQueue());
                    }
                    // Paper end - remove streams
        """);
        source.replace("head StrictQueue/FixedPriorityQueue/isEmpty()/block", "tail StrictQueue/FixedPriorityQueue/isEmpty()", """
                    // Paper start - remove streams
                    // why are we doing streams every time we might want to execute a task?
                    for (int i = 0, len = this.queueList.size(); i < len; ++i) {
                        Queue<Runnable> queue = this.queueList.get(i);
                        if (!queue.isEmpty()) {
                            return false;
                        }
                    }
                    return true;
                    // Paper end - remove streams
        """);
    }
}
