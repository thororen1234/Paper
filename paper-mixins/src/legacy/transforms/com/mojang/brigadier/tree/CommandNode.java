package io.papermc.paper.transforms.com.mojang.brigadier.tree;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandNode implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head CommandNode", "after CommandNode/children", """
            private Map<String, CommandNode<S>> children = com.google.common.collect.Maps.newTreeMap(); // Paper - Switch to tree map for automatic sorting
        """);
        //? if >= 1.19.4 {
        source.insert("after CommandNode/command", """
            public LiteralCommandNode<CommandSourceStack> clientNode = null; // Paper
        """);
        //?}
        source.replace("head CommandNode/canUse(S)/block [3/4]", "before CommandNode/canUse(S)/return [1/2]", """
                        ((CommandSourceStack) source).currentCommand.put(Thread.currentThread(), this); // Paper
        """);
        source.replace("CommandNode/canUse(S)/null_literal", """
                        ((CommandSourceStack) source).currentCommand.remove(Thread.currentThread()); // Paper
        """);
        source.insert("tail CommandNode/addChild(CommandNode<S>)", """

                // Paper - Remove manual sorting, it is no longer needed
        """);
    }
}
