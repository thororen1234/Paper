package io.papermc.paper.transforms.net.minecraft.world;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BossBattle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before use java", """
        import io.papermc.paper.adventure.PaperAdventure;
        """);
        source.insert("after BossBattle/g", """
            public net.kyori.adventure.bossbar.BossBar adventure; // Paper
        """);
        source.insert("head BossBattle/j()", """
                if(this.adventure != null) return PaperAdventure.asVanilla(this.adventure.name()); // Paper
        """);
        source.insert("head BossBattle/a(IChatBaseComponent)", """
                if (this.adventure != null) this.adventure.name(PaperAdventure.asAdventure(ichatbasecomponent)); // Paper
        """);
        source.insert("head BossBattle/getProgress()", """
                if (this.adventure != null) return this.adventure.progress(); // Paper
        """);
        source.insert("head BossBattle/a(float)", """
                if (this.adventure != null) this.adventure.progress(f); // Paper
        """);
        source.insert("head BossBattle/l()", """
                if (this.adventure != null) return PaperAdventure.asVanilla(this.adventure.color()); // Paper
        """);
        source.insert("head BossBattle/a(BossBattle.BarColor)", """
                if(this.adventure != null) this.adventure.color(PaperAdventure.asAdventure(bossbattle_barcolor)); // Paper
        """);
        source.insert("head BossBattle/m()", """
                if(this.adventure != null) return PaperAdventure.asVanilla(this.adventure.overlay()); // Paper
        """);
        source.insert("head BossBattle/a(BossBattle.BarStyle)", """
                if(this.adventure != null) this.adventure.overlay(PaperAdventure.asAdventure(bossbattle_barstyle)); // Paper
        """);
        source.insert("head BossBattle/isDarkenSky()", """
                if(this.adventure != null) return this.adventure.hasFlag(net.kyori.adventure.bossbar.BossBar.Flag.DARKEN_SCREEN); // Paper
        """);
        source.insert("head BossBattle/a(boolean)", """
                if(this.adventure != null) PaperAdventure.setFlag(this.adventure, net.kyori.adventure.bossbar.BossBar.Flag.DARKEN_SCREEN, flag); // Paper
        """);
        source.insert("head BossBattle/isPlayMusic()", """
                if(this.adventure != null) return this.adventure.hasFlag(net.kyori.adventure.bossbar.BossBar.Flag.PLAY_BOSS_MUSIC); // Paper
        """);
        source.insert("head BossBattle/b(boolean)", """
                if(this.adventure != null) PaperAdventure.setFlag(this.adventure, net.kyori.adventure.bossbar.BossBar.Flag.PLAY_BOSS_MUSIC, flag); // Paper
        """);
        source.insert("head BossBattle/c(boolean)", """
                if(this.adventure != null) PaperAdventure.setFlag(this.adventure, net.kyori.adventure.bossbar.BossBar.Flag.CREATE_WORLD_FOG, flag); // Paper
        """);
        source.insert("head BossBattle/isCreateFog()", """
                if(this.adventure != null) return this.adventure.hasFlag(net.kyori.adventure.bossbar.BossBar.Flag.CREATE_WORLD_FOG); // Paper
        """);
    }
}
