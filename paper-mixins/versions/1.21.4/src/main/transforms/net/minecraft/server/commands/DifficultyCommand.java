package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DifficultyCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DifficultyCommand/setDifficulty(CommandSourceStack, Difficulty)/if", "after DifficultyCommand/setDifficulty(CommandSourceStack, Difficulty)/equal_to", """
                if (source.getLevel().getDifficulty() == difficulty) { // CraftBukkit
        """);
        source.replace("DifficultyCommand/setDifficulty(CommandSourceStack, Difficulty)/call setDifficulty", """
                    server.setDifficulty(source.getLevel(), difficulty, true); // Paper - per level difficulty; don't skip other difficulty-changing logic (fix upstream's fix)
        """);
    }
}
