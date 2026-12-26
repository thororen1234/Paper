package io.papermc.paper.transforms.com.mojang.brigadier.tree;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandNode implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CommandNode/command", """
            public LiteralCommandNode<CommandSourceStack> clientNode; // Paper - Brigadier API
        """);
        source.replace("head CommandNode/canUse(S)/block [3/4]", "before CommandNode/canUse(S)/return [1/2]", """
                        ((CommandSourceStack) source).currentCommand.put(Thread.currentThread(), this); // Paper - Thread Safe Vanilla Command permission checking
        """);
        source.replace("CommandNode/canUse(S)/null_literal", """
                        ((CommandSourceStack) source).currentCommand.remove(Thread.currentThread()); // Paper - Thread Safe Vanilla Command permission checking
        """);
    }
}
