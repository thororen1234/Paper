package io.papermc.paper.transforms.net.minecraft.world.scores;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ScoreboardSaveData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ScoreboardSaveData/saveTeams()/playerTeam",
        //? if >= 1.20.4 {
            """
                    if (!io.papermc.paper.configuration.GlobalConfiguration.get().scoreboards.saveEmptyScoreboardTeams && playerTeam.getPlayers().isEmpty()) continue; // Paper - Don't save empty scoreboard teams to scoreboard.dat
        """);
        //?} else if >= 1.19.4 {
        /*    """
                    if (!io.papermc.paper.configuration.GlobalConfiguration.get().scoreboards.saveEmptyScoreboardTeams && playerTeam.getPlayers().isEmpty()) continue; // Paper
        """);
        *///?} else {
        /*    """
                    if (!com.destroystokyo.paper.PaperConfig.saveEmptyScoreboardTeams && playerTeam.getPlayers().isEmpty()) continue; // Paper
        """);
        *///?}
    }
}
