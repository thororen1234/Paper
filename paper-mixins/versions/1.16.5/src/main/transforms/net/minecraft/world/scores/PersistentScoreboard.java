package io.papermc.paper.transforms.net.minecraft.world.scores;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PersistentScoreboard implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PersistentScoreboard/a()/scoreboardteam", """
                    if (!com.destroystokyo.paper.PaperConfig.saveEmptyScoreboardTeams && scoreboardteam.getPlayerNameSet().isEmpty()) continue; // Paper
        """);
    }
}
