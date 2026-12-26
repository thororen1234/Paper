package io.papermc.paper.transforms.net.minecraft.world;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BossEvent implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BossEvent/createWorldFog", "    public net.kyori.adventure.bossbar.BossBar adventure; // Paper\n");
        source.insert("before BossEvent/getName()/use this", """
                if (this.adventure != null) return io.papermc.paper.adventure.PaperAdventure.asVanilla(this.adventure.name()); // Paper
        """);
        source.insert("before BossEvent/setName(Component)/use this", """
                if (this.adventure != null) this.adventure.name(io.papermc.paper.adventure.PaperAdventure.asAdventure(name)); // Paper
        """);
        source.insert("before BossEvent/getProgress()/use this", "        if (this.adventure != null) return this.adventure.progress(); // Paper\n");
        source.insert("before BossEvent/setProgress(float)/use this", "        if (this.adventure != null) this.adventure.progress(progress); // Paper\n");
        source.insert("before BossEvent/getColor()/use this", """
                if (this.adventure != null) return io.papermc.paper.adventure.PaperAdventure.asVanilla(this.adventure.color()); // Paper
        """);
        source.insert("before BossEvent/setColor(BossEvent.BossBarColor)/use this", """
                if (this.adventure != null) this.adventure.color(io.papermc.paper.adventure.PaperAdventure.asAdventure(color)); // Paper
        """);
        source.insert("before BossEvent/getOverlay()/use this", """
                if (this.adventure != null) return io.papermc.paper.adventure.PaperAdventure.asVanilla(this.adventure.overlay()); // Paper
        """);
        source.insert("before BossEvent/setOverlay(BossEvent.BossBarOverlay)/use this", """
                if (this.adventure != null) this.adventure.overlay(io.papermc.paper.adventure.PaperAdventure.asAdventure(overlay)); // Paper
        """);
        source.insert("before BossEvent/shouldDarkenScreen()/use this", """
                if (this.adventure != null) return this.adventure.hasFlag(net.kyori.adventure.bossbar.BossBar.Flag.DARKEN_SCREEN); // Paper
        """);
        source.insert("before BossEvent/setDarkenScreen(boolean)/use darkenScreen", """
                if (this.adventure != null) io.papermc.paper.adventure.PaperAdventure.setFlag(this.adventure, net.kyori.adventure.bossbar.BossBar.Flag.DARKEN_SCREEN, darkenScreen); // Paper
        """);
        source.insert("before BossEvent/shouldPlayBossMusic()/use this", """
                if (this.adventure != null) return this.adventure.hasFlag(net.kyori.adventure.bossbar.BossBar.Flag.PLAY_BOSS_MUSIC); // Paper
        """);
        source.insert("before BossEvent/setPlayBossMusic(boolean)/use playBossMusic", """
                if (this.adventure != null) io.papermc.paper.adventure.PaperAdventure.setFlag(this.adventure, net.kyori.adventure.bossbar.BossBar.Flag.PLAY_BOSS_MUSIC, playBossMusic); // Paper
        """);
        source.insert("before BossEvent/setCreateWorldFog(boolean)/use createWorldFog", """
                if (this.adventure != null) io.papermc.paper.adventure.PaperAdventure.setFlag(this.adventure, net.kyori.adventure.bossbar.BossBar.Flag.CREATE_WORLD_FOG, createWorldFog); // Paper
        """);
        source.insert("before BossEvent/shouldCreateWorldFog()/use this", """
                if (this.adventure != null) return this.adventure.hasFlag(net.kyori.adventure.bossbar.BossBar.Flag.CREATE_WORLD_FOG); // Paper
        """);
    }
}
