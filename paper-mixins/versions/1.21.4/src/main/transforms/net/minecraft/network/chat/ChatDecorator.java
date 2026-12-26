package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChatDecorator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ChatDecorator/PLAIN", """
            ChatDecorator PLAIN = (player, message) -> java.util.concurrent.CompletableFuture.completedFuture(message); // Paper - adventure; support async chat decoration events
        """);
        source.replace("tail ChatDecorator/decorate(ServerPlayer, Component)", "tail ChatDecorator", """
            @io.papermc.paper.annotation.DoNotUse @Deprecated // Paper - adventure; support chat decoration events (callers should use the overload with CommandSourceStack)
            java.util.concurrent.CompletableFuture<Component> decorate(@Nullable ServerPlayer player, Component message); // Paper - adventure; support async chat decoration events

            // Paper start - adventure; support async chat decoration events
            default java.util.concurrent.CompletableFuture<Component> decorate(@Nullable ServerPlayer sender, @Nullable net.minecraft.commands.CommandSourceStack commandSourceStack, Component message) {
                throw new UnsupportedOperationException("Must override this implementation");
            }
            // Paper end - adventure; support async chat decoration events
        """);
    }
}
