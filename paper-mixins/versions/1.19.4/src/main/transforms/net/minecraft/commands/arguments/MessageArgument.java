package io.papermc.paper.transforms.net.minecraft.commands.arguments;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MessageArgument implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before MessageArgument/resolveSignedMessage(Consumer<PlayerChatMessage>, CommandSourceStack, PlayerChatMessage)/call decorate", "before MessageArgument/resolveSignedMessage(Consumer<PlayerChatMessage>, CommandSourceStack, PlayerChatMessage)/executor", """
                CompletableFuture<net.minecraft.network.chat.ChatDecorator.Result> completableFuture2 = minecraftServer.getChatDecorator().decorate(source.getPlayer(), source, message.decoratedContent()); // Paper
        """);
        source.replace("after MessageArgument/resolveSignedMessage(Consumer<PlayerChatMessage>, CommandSourceStack, PlayerChatMessage)/void_", "after MessageArgument/resolveSignedMessage(Consumer<PlayerChatMessage>, CommandSourceStack, PlayerChatMessage)/call join", """
                        PlayerChatMessage playerChatMessage2 = message.withUnsignedContent(completableFuture2.join().component()).filter(completableFuture.join().mask()); // Paper
        """);
        source.replace("after MessageArgument/resolveDisguisedMessage(Consumer<PlayerChatMessage>, CommandSourceStack, PlayerChatMessage)/call getServer", "before MessageArgument/resolveDisguisedMessage(Consumer<PlayerChatMessage>, CommandSourceStack, PlayerChatMessage)/executor", """
                CompletableFuture<net.minecraft.network.chat.ChatDecorator.Result> completableFuture = minecraftServer.getChatDecorator().decorate(source.getPlayer(), source, message.decoratedContent()); // Paper
        """);
        source.replace("after MessageArgument/resolveDisguisedMessage(Consumer<PlayerChatMessage>, CommandSourceStack, PlayerChatMessage)/content", "after MessageArgument/resolveDisguisedMessage(Consumer<PlayerChatMessage>, CommandSourceStack, PlayerChatMessage)/call accept", """
                        callback.accept(message.withUnsignedContent(content.component())); // Paper
        """);
    }
}
