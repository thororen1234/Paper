package io.papermc.paper.transforms.com.mojang.brigadier;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandDispatcher implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CommandDispatcher/parseNodes(CommandNode<S>, StringReader, CommandContextBuilder<S>)/call getRelevantNodes", """
                for (final CommandNode<S> child : node.getRelevantNodes(originalReader, source)) { // Paper - prioritize mc commands in function parsing
        """);
        source.insert("after CommandDispatcher/parseNodes(CommandNode<S>, StringReader, CommandContextBuilder<S>)/reader", """
                    boolean stop = false; // Paper - Handle non-recoverable exceptions
        """);
        source.insert("before CommandDispatcher/parseNodes(CommandNode<S>, StringReader, CommandContextBuilder<S>)/use RuntimeException", """
                            // Paper start - Handle non-recoverable exceptions
                        } catch (final io.papermc.paper.brigadier.TagParseCommandSyntaxException e) {
                            stop = true;
                            throw e;
                            // Paper end - Handle non-recoverable exceptions
        """);
        source.insert("after CommandDispatcher/parseNodes(CommandNode<S>, StringReader, CommandContextBuilder<S>)/call setCursor", """
                        if (stop) return new ParseResults<>(contextSoFar, originalReader, errors); // Paper - Handle non-recoverable exceptions
        """);
        source.replace("CommandDispatcher/getSmartUsage(CommandNode<S>, S, boolean, boolean)/call canUse [1/2]", """
                if (source != null && !node.canUse(source)) { // Paper
        """);
        source.replace("CommandDispatcher/getSmartUsage(CommandNode<S>, S, boolean, boolean)/call filter", """
                        final Collection<CommandNode<S>> children = node.getChildren().stream().filter(c -> source == null || c.canUse(source)).collect(Collectors.toList()); // Paper
        """);
        source.replace("CommandDispatcher/getCompletionSuggestions(ParseResults<S>, int)/call build", """
                        if (node.canUse(nodeBeforeCursor.context.getSource())) future = node.listSuggestions(nodeBeforeCursor.context.build(truncatedInput), new SuggestionsBuilder(truncatedInput, truncatedInputLowerCase, start)); // Paper - Don't suggest if the requirement isn't met
        """);
        source.replace("CommandDispatcher/getCompletionSuggestions(ParseResults<S>, int)/call allOf", """
                // Paper start - propagate failures
                CompletableFuture.allOf(futures).whenComplete(($, throwable) -> {
                    if (throwable != null) {
                        result.completeExceptionally(throwable);
                        return;
                    }
                    // Paper end - propagate failures
        """);
    }
}
