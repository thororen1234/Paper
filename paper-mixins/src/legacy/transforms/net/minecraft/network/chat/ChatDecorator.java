package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChatDecorator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access level", """
        import java.util.concurrent.CompletableFuture; // Paper
        """);
        source.replace("ChatDecorator/PLAIN", """
            ChatDecorator PLAIN = (sender, message) -> CompletableFuture.completedFuture(message); // Paper - adventure; support async chat decoration events
        """);
        source.replace("tail ChatDecorator/decorate(ServerPlayer, Component)", "tail ChatDecorator", """
            @io.papermc.paper.annotation.DoNotUse @Deprecated // Paper - adventure; support chat decoration events (callers should use the overload with CommandSourceStack)
            CompletableFuture<Component> decorate(@Nullable ServerPlayer sender, Component message); // Paper - adventure; support async chat decoration events

            // Paper start - adventure; support async chat decoration events
            default CompletableFuture<Component> decorate(@Nullable ServerPlayer sender, @Nullable net.minecraft.commands.CommandSourceStack commandSourceStack, Component message) {
                throw new UnsupportedOperationException("Must override this implementation");
            }
            // Paper end - adventure; support async chat decoration events
        """);
    }
}
