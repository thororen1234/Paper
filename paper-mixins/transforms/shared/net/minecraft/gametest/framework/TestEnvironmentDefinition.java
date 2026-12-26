package io.papermc.paper.transforms.net.minecraft.gametest.framework;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TestEnvironmentDefinition implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TestEnvironmentDefinition/SetDifficulty/setup(ServerLevel)/call getServer", """
                    level.getServer().setDifficulty(level, this.difficulty, null, true); // Paper
        """);
        source.replace("TestEnvironmentDefinition/SetDifficulty/teardown(ServerLevel, Difficulty)/call getServer", """
                    level.getServer().setDifficulty(level, saveData, null, true); // Paper
        """);
        source.replace("TestEnvironmentDefinition/SetGameRules/setup(ServerLevel)/call setAll", """
                    gameRules.setAll(this.gameRulesMap, level); // Paper - per-world game rules
        """);
        source.replace("TestEnvironmentDefinition/SetGameRules/teardown(ServerLevel, GameRuleMap)/call setAll", """
                    level.getGameRules().setAll(saveData, level); // Paper - per-world game rules
        """);
        source.replace("TestEnvironmentDefinition/Weather/Type/apply(ServerLevel)/call getServer", """
                        level.getServer().setWeatherParameters(level, this.clearTime, this.rainTime, this.raining, this.thundering); // Paper - per-level WeatherData
        """);
    }
}
