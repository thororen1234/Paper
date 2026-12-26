package io.papermc.paper.transforms.net.minecraft.world.scores;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ScoreboardSaveData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before ScoreboardSaveData/saveTeams(HolderLookup.Provider)/compoundTag",
            //?} else {
            /*"after ScoreboardSaveData/saveTeams(HolderLookup.Provider)/playerTeam",
            *///?}
            """
                    if (!io.papermc.paper.configuration.GlobalConfiguration.get().scoreboards.saveEmptyScoreboardTeams && playerTeam.getPlayers().isEmpty()) continue; // Paper - Don't save empty scoreboard teams to scoreboard.dat
        """);
    }
}
