package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CrashReport implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail CrashReport/i()", """
                this.d.a("CraftBukkit Information", (CrashReportCallable) new org.bukkit.craftbukkit.CraftCrashReport()); // CraftBukkit
        """);
        source.insert("head CrashReport/a(Throwable, String)", """
                if (throwable instanceof ThreadDeath) com.destroystokyo.paper.util.SneakyThrow.sneaky(throwable); // Paper
        """);
    }
}
