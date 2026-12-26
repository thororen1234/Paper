package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LevelSettings implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LevelSettings/DifficultySettings", """
            // Paper start
            public LevelSettings withLevelName(String name) {
                return new LevelSettings(name, this.gameType, this.difficultySettings, this.allowCommands, this.dataConfiguration);
            }

            public LevelSettings withHardcore(boolean hardcore) {
                return new LevelSettings(this.levelName, this.gameType, new LevelSettings.DifficultySettings(this.difficultySettings.difficulty(), hardcore, this.difficultySettings.locked()), this.allowCommands, this.dataConfiguration);
            }
            // Paper end

        """);
    }
}
