package io.papermc.paper.transforms.net.minecraft.server.jsonrpc;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class JsonRpcNotificationService implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("JsonRpcNotificationService/onGameRuleChanged(GameRule<T>, T)/value", """
            public <T> void onGameRuleChanged(net.minecraft.server.level.ServerLevel level, final GameRule<T> gameRule, final T value) { // Paper - per-world game rules (add level param)
                if (level != level.getServer().overworld()) return; // Paper - per-world game rules - use overworld for vanilla protocol
        """);
    }
}
