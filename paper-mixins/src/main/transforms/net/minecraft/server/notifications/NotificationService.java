package io.papermc.paper.transforms.net.minecraft.server.notifications;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NotificationService implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("NotificationService/onGameRuleChanged(GameRule<T>, T)", """
            <T> void onGameRuleChanged(net.minecraft.server.level.ServerLevel level, GameRule<T> gameRule, T value); // Paper - per-world game rules (add level param)
        """);
    }
}
