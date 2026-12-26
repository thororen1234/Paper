package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DifficultyCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.19.4 {
            "before DifficultyCommand/setDifficulty(CommandSourceStack, Difficulty)/call setDifficulty", "before DifficultyCommand/setDifficulty(CommandSourceStack, Difficulty)/string_literal",
            //?} else {
            /*"before DifficultyCommand/setDifficulty(CommandSourceStack, Difficulty)/call setDifficulty", "before DifficultyCommand/setDifficulty(CommandSourceStack, Difficulty)/new_array",
            *///?}
            """
                    minecraftserver.setDifficulty(worldServer, difficulty, true); // Paper - don't skip other difficulty-changing logic (fix upstream's fix)
        """);
    }
}
