package io.papermc.paper.transforms.net.minecraft;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CrashReport implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head CrashReport/<init>(String, Throwable)", """
                io.papermc.paper.util.StacktraceDeobfuscator.INSTANCE.deobfuscateThrowable(cause); // Paper
        """);
        source.insert("head CrashReport/forThrowable(Throwable, String)", """
                if (cause instanceof ThreadDeath) com.destroystokyo.paper.util.SneakyThrow.sneaky(cause); // Paper
        """);
        //? if >= 1.20.4 {
        source.replace("head CrashReport/preload()", "after CrashReport/preload()/call allocate", """
                // MemoryReserve.allocate(); // Paper - Disable memory reserve allocating
        """);
        //?}
    }
}
