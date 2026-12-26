package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MethodProfiler implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """
        // Paper - Remove this system - we have a more efficient Timings system
        /*
        class MethodProfiler {
        """);
        source.replace("before MethodProfiler", "before MethodProfiler/b", """
            public static final boolean ENABLED = Boolean.getBoolean("enableDebugMethodProfiler"); // CraftBukkit - disable unless specified in JVM arguments
        """);
        source.insert("head MethodProfiler/a()", """
                if (!ENABLED) return;  // CraftBukkit
        """);
        source.insert("head MethodProfiler/a(String)", """
                if (!ENABLED) return;  // CraftBukkit
        """);
        source.insert("head MethodProfiler/b()", """
                if (!ENABLED) return;  // CraftBukkit
        """);
        source.replace("head MethodProfiler/b(String)", "before MethodProfiler/b(String)/call emptyList", """
                if (!ENABLED || !this.a) {  // CraftBukkit
        """);
        source.insert("head MethodProfiler/c(String)", """
                if (!ENABLED) return;  // CraftBukkit
        """);
        source.insert("head MethodProfiler/c()", """
                if (!ENABLED) return "[DISABLED]";  // CraftBukkit
        """);
        source.replace("before MethodProfiler/ProfilerInfo/compareTo(Object)", "head MethodProfiler/ProfilerInfo/compareTo(Object)", """
                public int compareTo(MethodProfiler.ProfilerInfo object) { // CraftBukkit: decompile error
        """);
        source.insert("after MethodProfiler", """
        */

        public class MethodProfiler {
            public boolean a;

            MethodProfiler() {}

            public final void a() {}

            public final void a(String s) {}

            public final void b() {}

            public final void c(String s) {}

            public final String c() {
                return null;
            }
        }
        """);
    }
}
