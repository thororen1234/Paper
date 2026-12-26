package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MethodProfiler implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before MethodProfiler/a", """
            public static final boolean ENABLED = Boolean.getBoolean("enableDebugMethodProfiler"); // CraftBukkit - disable unless specified in JVM arguments
        """);
        source.insert("head MethodProfiler/a(int)", """
                if (!ENABLED) return; // CraftBukkit
        """);
        source.insert("head MethodProfiler/enter(String)", """
                if (!ENABLED) return; // CraftBukkit
        """);
        source.insert("head MethodProfiler/a(Supplier<String>)", """
                if (!ENABLED) return; // CraftBukkit
        """);
        source.insert("head MethodProfiler/exit()", """
                if (!ENABLED) return; // CraftBukkit
        """);
        source.insert("head MethodProfiler/b(String)", """
                if (!ENABLED) return Collections.emptyList(); // CraftBukkit
        """);
        source.insert("head MethodProfiler/exitEnter(String)", """
                if (!ENABLED) return; // CraftBukkit
        """);
        source.insert("head MethodProfiler/f()", """
                if (!ENABLED) return "[DISABLED]"; // CraftBukkit
        """);
    }
}
