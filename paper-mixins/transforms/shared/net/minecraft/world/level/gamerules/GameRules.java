package io.papermc.paper.transforms.net.minecraft.world.level.gamerules;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameRules implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("GameRules/set(GameRule<T>, T, MinecraftServer)/value", """
            public <T> void set(final GameRule<T> gameRule, final T value, final net.minecraft.server.level.@Nullable ServerLevel level) { // Paper - per-world game rules
        """);
        source.replace("before GameRules/set(GameRule<T>, T, MinecraftServer)/not_equal_to", "after GameRules/set(GameRule<T>, T, MinecraftServer)/call onGameRuleChanged", """
                    // Paper start - per-world game rules
                    if (level != null) {
                        level.getServer().onGameRuleChanged(level, gameRule, value);
                        // Paper end - per-world game rules
        """);
        source.replace("before GameRules/setAll(GameRules, MinecraftServer)", "after GameRules/setAll(GameRules, MinecraftServer)/call setAll", """
            // Paper start - per-world game rules
            public void setAll(final GameRules other, final net.minecraft.server.level.@Nullable ServerLevel level) {
                this.setAll(other.rules, level);
                // Paper end - per-world game rules
        """);
        source.replace("before GameRules/setAll(GameRuleMap, MinecraftServer)", "after GameRules/setAll(GameRuleMap, MinecraftServer)/call keySet", """
            // Paper start - per-world game rules
            public void setAll(final GameRuleMap gameRulesMap, final net.minecraft.server.level.@Nullable ServerLevel level) {
                gameRulesMap.keySet().forEach(gameRule -> this.setFromOther(gameRulesMap, (GameRule<?>)gameRule, level));
                // Paper end - per-world game rules
        """);
        source.replace("before GameRules/setFromOther(GameRuleMap, GameRule<T>, MinecraftServer)", "after GameRules/setFromOther(GameRuleMap, GameRule<T>, MinecraftServer)/call set", """
            // Paper start - per-world game rules
            private <T> void setFromOther(final GameRuleMap gameRulesMap, final GameRule<T> gameRule, final net.minecraft.server.level.@Nullable ServerLevel level) {
                this.set(gameRule, Objects.requireNonNull(gameRulesMap.get(gameRule)), level);
                // Paper end - per-world game rules
        """);
    }
}
