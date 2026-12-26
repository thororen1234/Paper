package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DifficultyCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DifficultyCommand/setDifficulty(CommandSourceStack, Difficulty)/if", "before DifficultyCommand/setDifficulty(CommandSourceStack, Difficulty)/throw", """
                net.minecraft.server.level.ServerLevel level = source.getLevel(); // Paper
                if (level.serverLevelData.getDifficulty() == difficulty) { // Paper
        """);
        source.replace("before DifficultyCommand/setDifficulty(CommandSourceStack, Difficulty)/call setDifficulty", "before DifficultyCommand/setDifficulty(CommandSourceStack, Difficulty)/string_literal", """
                    minecraftServer.setDifficulty(level, difficulty, true); // Paper - use world
        """);
    }
}
