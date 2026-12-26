package io.papermc.paper.transforms.net.minecraft.server.bossevents;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BossBattleCustom implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BossBattleCustom", """
        // CraftBukkit start
        import org.bukkit.boss.KeyedBossBar;
        import org.bukkit.craftbukkit.boss.CraftKeyedBossbar;
        // CraftBukkit end

        """);
        source.insert("after BossBattleCustom/k", """
            // CraftBukkit start
            private KeyedBossBar bossBar;

            public KeyedBossBar getBukkitEntity() {
                if (bossBar == null) {
                    bossBar = new CraftKeyedBossbar(this);
                }
                return bossBar;
            }
            // CraftBukkit end
        """);
    }
}
