package io.papermc.paper.transforms.net.minecraft.commands.arguments;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MessageArgument implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before MessageArgument/resolveChatMessage(CommandContext<CommandSourceStack>, String, Consumer<PlayerChatMessage>)/call getSource", """
                // Paper start - brig message argument support
                resolveChatMessage(message, context, key, callback);
            }
            public static void resolveChatMessage(MessageArgument.Message message, CommandContext<CommandSourceStack> context, String key, Consumer<PlayerChatMessage> callback) throws CommandSyntaxException {
                // Paper end - brig message argument support
        """);
        source.replace("before MessageArgument/resolveSignedMessage(Consumer<PlayerChatMessage>, CommandSourceStack, PlayerChatMessage)/component", "after MessageArgument/resolveSignedMessage(Consumer<PlayerChatMessage>, CommandSourceStack, PlayerChatMessage)/call mask", """
                // Paper start - support asynchronous chat decoration
                CompletableFuture<Component> componentFuture = server.getChatDecorator().decorate(source.getPlayer(), source, message.decoratedContent());
                source.getChatMessageChainer().append(CompletableFuture.allOf(completableFuture, componentFuture), filtered -> {
                    PlayerChatMessage playerChatMessage = message.withUnsignedContent(componentFuture.join()).filter(completableFuture.join().mask());
                    // Paper end - support asynchronous chat decoration
        """);
        source.replace("before MessageArgument/resolveDisguisedMessage(Consumer<PlayerChatMessage>, CommandSourceStack, PlayerChatMessage)/component", "tail MessageArgument/resolveDisguisedMessage(Consumer<PlayerChatMessage>, CommandSourceStack, PlayerChatMessage)", """
                // Paper start - support asynchronous chat decoration
                CompletableFuture<Component> componentFuture = chatDecorator.decorate(source.getPlayer(), source, message.decoratedContent());
                source.getChatMessageChainer().append(componentFuture, (result) -> callback.accept(message.withUnsignedContent(result)));
                // Paper end - support asynchronous chat decoration
        """);
    }
}
