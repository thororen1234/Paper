package io.papermc.paper.transforms.net.minecraft.server.notifications;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NotificationManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before NotificationManager/onGameRuleChanged(GameRule<T>, T)/value", "after NotificationManager/onGameRuleChanged(GameRule<T>, T)/call forEach", """
            public <T> void onGameRuleChanged(net.minecraft.server.level.ServerLevel level, final GameRule<T> gameRule, final T value) { // Paper - per-world game rules (add level param)
                this.notificationServices.forEach(notificationService -> notificationService.onGameRuleChanged(level, gameRule, value)); // Paper - per-world game rules (add level param)
        """);
    }
}
