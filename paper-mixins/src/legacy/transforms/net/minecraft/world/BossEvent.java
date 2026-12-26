package io.papermc.paper.transforms.net.minecraft.world;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BossEvent implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BossEvent/createWorldFog", """
            public net.kyori.adventure.bossbar.BossBar adventure; // Paper
        """);
        source.insert("head BossEvent/getName()", """
                if (this.adventure != null) return io.papermc.paper.adventure.PaperAdventure.asVanilla(this.adventure.name()); // Paper
        """);
        source.insert("head BossEvent/setName(Component)", """
                if (this.adventure != null) this.adventure.name(io.papermc.paper.adventure.PaperAdventure.asAdventure(name)); // Paper
        """);
        source.insert("head BossEvent/getProgress()", """
                if (this.adventure != null) return this.adventure.progress(); // Paper
        """);
        source.insert("head BossEvent/setProgress(float)",
        //? if >= 1.21.4 {
            """
                if (this.adventure != null) this.adventure.progress(progress); // Paper
        """);
        //?} else if >= 1.18.2 {
        /*    """
                if (this.adventure != null) this.adventure.progress(percent); // Paper
        """);
        *///?} else {
        /*    """
                if (this.adventure != null) this.adventure.progress(percentage); // Paper
        """);
        *///?}
        source.insert("head BossEvent/getColor()", """
                if (this.adventure != null) return io.papermc.paper.adventure.PaperAdventure.asVanilla(this.adventure.color()); // Paper
        """);
        source.insert("head BossEvent/setColor(BossEvent.BossBarColor)", """
                if (this.adventure != null) this.adventure.color(io.papermc.paper.adventure.PaperAdventure.asAdventure(color)); // Paper
        """);
        source.insert("head BossEvent/getOverlay()", """
                if (this.adventure != null) return io.papermc.paper.adventure.PaperAdventure.asVanilla(this.adventure.overlay()); // Paper
        """);
        source.insert("head BossEvent/setOverlay(BossEvent.BossBarOverlay)",
        //? if >= 1.21.4 {
            """
                if (this.adventure != null) this.adventure.overlay(io.papermc.paper.adventure.PaperAdventure.asAdventure(overlay)); // Paper
        """);
        //?} else {
        /*    """
                if (this.adventure != null) this.adventure.overlay(io.papermc.paper.adventure.PaperAdventure.asAdventure(style)); // Paper
        """);
        *///?}
        source.insert("head BossEvent/shouldDarkenScreen()", """
                if (this.adventure != null) return this.adventure.hasFlag(net.kyori.adventure.bossbar.BossBar.Flag.DARKEN_SCREEN); // Paper
        """);
        source.insert("head BossEvent/setDarkenScreen(boolean)", """
                if (this.adventure != null) io.papermc.paper.adventure.PaperAdventure.setFlag(this.adventure, net.kyori.adventure.bossbar.BossBar.Flag.DARKEN_SCREEN, darkenSky); // Paper
        """);
        source.insert("head BossEvent/shouldPlayBossMusic()", """
                if (this.adventure != null) return this.adventure.hasFlag(net.kyori.adventure.bossbar.BossBar.Flag.PLAY_BOSS_MUSIC); // Paper
        """);
        source.insert("head BossEvent/setPlayBossMusic(boolean)",
        //? if >= 1.21.4 {
            """
                if (this.adventure != null) io.papermc.paper.adventure.PaperAdventure.setFlag(this.adventure, net.kyori.adventure.bossbar.BossBar.Flag.PLAY_BOSS_MUSIC, playEndBossMusic); // Paper
        """);
        //?} else {
        /*    """
                if (this.adventure != null) io.papermc.paper.adventure.PaperAdventure.setFlag(this.adventure, net.kyori.adventure.bossbar.BossBar.Flag.PLAY_BOSS_MUSIC, dragonMusic); // Paper
        """);
        *///?}
        source.insert("head BossEvent/setCreateWorldFog(boolean)",
        //? if >= 1.21.4 {
            """
                if (this.adventure != null) io.papermc.paper.adventure.PaperAdventure.setFlag(this.adventure, net.kyori.adventure.bossbar.BossBar.Flag.CREATE_WORLD_FOG, createFog); // Paper
        """);
        //?} else {
        /*    """
                if (this.adventure != null) io.papermc.paper.adventure.PaperAdventure.setFlag(this.adventure, net.kyori.adventure.bossbar.BossBar.Flag.CREATE_WORLD_FOG, thickenFog); // Paper
        """);
        *///?}
        source.insert("head BossEvent/shouldCreateWorldFog()", """
                if (this.adventure != null) return this.adventure.hasFlag(net.kyori.adventure.bossbar.BossBar.Flag.CREATE_WORLD_FOG); // Paper
        """);
    }
}
