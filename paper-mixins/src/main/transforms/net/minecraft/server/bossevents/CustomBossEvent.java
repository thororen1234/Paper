package io.papermc.paper.transforms.net.minecraft.server.bossevents;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CustomBossEvent implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CustomBossEvent/dirtyCallback", """
            // CraftBukkit start
            private org.bukkit.boss.@org.jspecify.annotations.Nullable KeyedBossBar bossBar;

            public org.bukkit.boss.KeyedBossBar getBukkitEntity() {
                if (this.bossBar == null) {
                    this.bossBar = new org.bukkit.craftbukkit.boss.CraftKeyedBossbar(this);
                }
                return this.bossBar;
            }
            // CraftBukkit end
        """);
    }
}
