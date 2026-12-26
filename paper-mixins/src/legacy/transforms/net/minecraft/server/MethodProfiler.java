package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MethodProfiler implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before MethodProfiler", """
        // CraftBukkit start - Strip down to empty methods, performance cost
        """);
        source.replace("before MethodProfiler/b", "after MethodProfiler/d", "");
        source.replace("after MethodProfiler/a", "tail MethodProfiler/<init>()", "");
        source.replace("head MethodProfiler/a()", "tail MethodProfiler/a()", "");
        source.replace("head MethodProfiler/a(String)", "tail MethodProfiler/a(String)", "");
        source.replace("head MethodProfiler/b()", "tail MethodProfiler/b()", "");
        source.replace("head MethodProfiler/b(String)", "tail MethodProfiler/b(String)", """
                return null;
        """);
        source.replace("head MethodProfiler/c(String)", "tail MethodProfiler/c(String)", "");
        source.replace("head MethodProfiler/c()", "tail MethodProfiler/c()", """
                return "";
        """);
        source.replace("before MethodProfiler/ProfilerInfo/compareTo(Object)", "head MethodProfiler/ProfilerInfo/compareTo(Object)",
        //? if >= 1.9.4 {
            """
                public int compareTo(MethodProfiler.ProfilerInfo object) { // CraftBukkit: decompile error
        """);
        //?} else {
        /*    """
                public int compareTo(MethodProfiler.ProfilerInfo object) {
        """);
        *///?}
    }
}
