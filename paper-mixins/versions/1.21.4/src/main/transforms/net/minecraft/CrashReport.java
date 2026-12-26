package io.papermc.paper.transforms.net.minecraft;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CrashReport implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head CrashReport/<init>(String, Throwable)", """
                io.papermc.paper.util.StacktraceDeobfuscator.INSTANCE.deobfuscateThrowable(exception); // Paper
        """);
        source.insert("tail CrashReport/<init>(String, Throwable)", """
                this.systemReport.setDetail("CraftBukkit Information", new org.bukkit.craftbukkit.CraftCrashReport()); // CraftBukkit
        """);
        source.replace("head CrashReport/preload()", "after CrashReport/preload()/call allocate", """
                //MemoryReserve.allocate(); // Paper - Disable memory reserve allocating
        """);
    }
}
