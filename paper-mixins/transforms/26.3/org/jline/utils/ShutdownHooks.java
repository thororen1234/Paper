package io.papermc.paper.transforms.org.jline.utils;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShutdownHooks implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ShutdownHooks/add(T)/equal_to", """
                if (false && hook == null) { // Paper - mitigate race condition with our logger shutdown hook & JLine's shutdown hook - prevent JLine's hook being added
        """);
        source.replace("ShutdownHooks/runTasks()/modifiers", """
            public static synchronized void runTasks() { // Paper - mitigate race condition with our logger shutdown hook & JLine's shutdown hook - public
        """);
        source.replace("ShutdownHooks/remove(Task)/equal_to", """
                if (false && hook == null) { // Paper - mitigate race condition with our logger shutdown hook & JLine's shutdown hook - prevent JLine's hook being added
        """);
    }
}
