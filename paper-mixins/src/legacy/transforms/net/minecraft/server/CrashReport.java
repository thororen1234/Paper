package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CrashReport implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail CrashReport/h()",
        //? if >= 1.9.4 {
            """
                this.d.a("CraftBukkit Information", (CrashReportCallable) new org.bukkit.craftbukkit.CraftCrashReport()); // CraftBukkit
        """);
        //?} else {
        /*    """
                this.d.a("CraftBukkit Information", (Callable) (new org.bukkit.craftbukkit.CraftCrashReport())); // CraftBukkit
        """);
        *///?}
    }
}
