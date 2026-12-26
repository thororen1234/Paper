package io.papermc.paper.transforms.net.minecraft;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CrashReport implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CrashReport/<init>(String, Throwable)/use t", """
                this.systemReport.setDetail("CraftBukkit Information", new org.bukkit.craftbukkit.CraftCrashReport()); // CraftBukkit
        """);
        source.replace("CrashReport/preload()/call allocate", "        //MemoryReserve.allocate(); // Paper - Disable memory reserve allocating\n");
    }
}
