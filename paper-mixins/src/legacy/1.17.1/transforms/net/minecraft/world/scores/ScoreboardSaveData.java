package io.papermc.paper.transforms.net.minecraft.world.scores;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ScoreboardSaveData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ScoreboardSaveData/saveTeams()/playerTeam", """
                    if (!com.destroystokyo.paper.PaperConfig.saveEmptyScoreboardTeams && playerTeam.getPlayers().isEmpty()) continue; // Paper
        """);
    }
}
