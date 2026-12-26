package io.papermc.paper.transforms.net.minecraft.commands.arguments;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MessageArgument implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before MessageArgument/resolveChatMessage(CommandContext<CommandSourceStack>, String, Consumer<PlayerChatMessage>)/call getSource", """
                // Paper start - brig message argument support
                resolveChatMessage(message, context, name, task);
            }

            public static void resolveChatMessage(final MessageArgument.Message message, final CommandContext<CommandSourceStack> context, final String name, final Consumer<PlayerChatMessage> task) throws CommandSyntaxException {
                // Paper end - brig message argument support
        """);
        source.replace("before MessageArgument/resolveSignedMessage(Consumer<PlayerChatMessage>, CommandSourceStack, PlayerChatMessage)/call decorate", "after MessageArgument/resolveSignedMessage(Consumer<PlayerChatMessage>, CommandSourceStack, PlayerChatMessage)/call mask", """
                // Paper start - support asynchronous chat decoration
                CompletableFuture<Component> decoratedFuture = server.getChatDecorator().decorate(sender.getPlayer(), sender, signedArgument.decoratedContent());
                sender.getChatMessageChainer().append(CompletableFuture.allOf(filteredFuture, decoratedFuture), filtered -> {
                    PlayerChatMessage filteredMessage = signedArgument.withUnsignedContent(decoratedFuture.join()).filter(filteredFuture.join().mask());
                    // Paper end - support asynchronous chat decoration
        """);
        source.replace("before MessageArgument/resolveDisguisedMessage(Consumer<PlayerChatMessage>, CommandSourceStack, PlayerChatMessage)/call decorate", "after MessageArgument/resolveDisguisedMessage(Consumer<PlayerChatMessage>, CommandSourceStack, PlayerChatMessage)/call accept", """
                // Paper start - support asynchronous chat decoration
                CompletableFuture<Component> decoratedFuture = decorator.decorate(sender.getPlayer(), sender, argument.decoratedContent());
                sender.getChatMessageChainer().append(decoratedFuture, result -> task.accept(argument.withUnsignedContent(result)));
                // Paper end - support asynchronous chat decoration
        """);
    }
}
