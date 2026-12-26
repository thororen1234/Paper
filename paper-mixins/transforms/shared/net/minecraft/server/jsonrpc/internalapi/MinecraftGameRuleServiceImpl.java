package io.papermc.paper.transforms.net.minecraft.server.jsonrpc.internalapi;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecraftGameRuleServiceImpl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after MinecraftGameRuleServiceImpl/jsonrpcLogger", """
            private @org.jspecify.annotations.Nullable GameRules gameRules; // Paper - per-world game rules
        """);
        source.insert("after MinecraftGameRuleServiceImpl/<init>(NotificationManager, JsonRpcLogger)/use jsonrpcLogger", """
                this.gameRules = null; // Paper - per-world game rules - cannot get game rules until server is started
        """);
        source.insert("before MinecraftGameRuleServiceImpl/server()", """
            // Paper start - per-world game rules
            public GameRules getGameRules() {
                if (this.gameRules == null) {
                    this.gameRules = this.server().overworld().getGameRules();
                }
                return this.gameRules;
            }
            // Paper end

        """);
        source.replace("MinecraftGameRuleServiceImpl/updateGameRule(GameRulesService.GameRuleUpdate<T>, ClientInfo)/call getGameRules", """
                GameRules gameRules = this.getGameRules(); // Paper - per-world game rules
        """);
        source.replace("MinecraftGameRuleServiceImpl/updateGameRule(GameRulesService.GameRuleUpdate<T>, ClientInfo)/call set", """
                gameRules.set(gameRule, newValue, this.server().overworld()); // Paper - per-world game rules - use overworld for vanilla protocol
        """);
        source.replace("MinecraftGameRuleServiceImpl/getAvailableGameRules()/call server", """
                return this.getGameRules().availableRules(); // Paper - per-world game rules
        """);
        source.replace("MinecraftGameRuleServiceImpl/getRuleValue(GameRule<T>)/call get", """
                return this.getGameRules().get(gameRule); // Paper - per-world game rules
        """);
    }
}
