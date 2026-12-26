package io.papermc.paper.transforms.com.mojang.brigadier;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandDispatcher implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CommandDispatcher/parseNodes(CommandNode<S>, StringReader, CommandContextBuilder<S>)/child", """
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
        source.insert("after CommandDispatcher/parseNodes(CommandNode<S>, StringReader, CommandContextBuilder<S>)/use cursor", """
                        if (stop) return new ParseResults<>(contextSoFar, originalReader, errors); // Paper - Handle non-recoverable exceptions
        """);
        source.replace("head CommandDispatcher/getSmartUsage(CommandNode<S>, S, boolean, boolean)", "after CommandDispatcher/getSmartUsage(CommandNode<S>, S, boolean, boolean)/use node [1/6]", """
                if (source != null && !node.canUse(source)) { // Paper
        """);
        source.replace("CommandDispatcher/getSmartUsage(CommandNode<S>, S, boolean, boolean)/c", """
                        final Collection<CommandNode<S>> children = node.getChildren().stream().filter(c -> source == null || c.canUse(source)).collect(Collectors.toList()); // Paper
        """);
        source.insert("before CommandDispatcher/getCompletionSuggestions(ParseResults<S>, int)/try", """
                    // Paper start - Don't suggest if the requirement isn't met
                    if (parent != this.root || node.canUse(context.getSource())) {
        """);
        source.replace("CommandDispatcher/getCompletionSuggestions(ParseResults<S>, int)/use node", """
                        future = node.listSuggestions(context.build(truncatedInput), new SuggestionsBuilder(truncatedInput, truncatedInputLowerCase, start)); // CraftBukkit
        """);
        source.insert("before CommandDispatcher/getCompletionSuggestions(ParseResults<S>, int)/use i", """
                    }
                    // Paper end - Don't suggest if the requirement isn't met
        """);
    }
}
