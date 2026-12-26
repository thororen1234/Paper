package io.papermc.paper.transforms.com.mojang.brigadier.tree;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandNode implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CommandNode/command", """
            public CommandNode<CommandSourceStack> clientNode; // Paper - Brigadier API
            public CommandNode<io.papermc.paper.command.brigadier.CommandSourceStack> unwrappedCached = null; // Paper - Brigadier Command API
            public CommandNode<io.papermc.paper.command.brigadier.CommandSourceStack> wrappedCached = null; // Paper - Brigadier Command API
        """);
        source.replace(
            //? if >= 1.21.3 {
            "head CommandNode/canUse(S)/block [3/4]", "after CommandNode/canUse(S)/use this [1/3]",
            //?} else {
            /*"head CommandNode/canUse(S)/block [3/4]", "before CommandNode/canUse(S)/return [1/2]",
            *///?}
            """
                        ((CommandSourceStack) source).currentCommand.put(Thread.currentThread(), this); // Paper - Thread Safe Vanilla Command permission checking
        """);
        source.replace("CommandNode/canUse(S)/null_literal", """
                        ((CommandSourceStack) source).currentCommand.remove(Thread.currentThread()); // Paper - Thread Safe Vanilla Command permission checking
        """);
        source.insert("head CommandNode/getRelevantNodes(StringReader)", """
                // Paper start - prioritize mc commands in function parsing
                return this.getRelevantNodes(input, null);
            }
            @org.jetbrains.annotations.ApiStatus.Internal
            public Collection<? extends CommandNode<S>> getRelevantNodes(final StringReader input, final Object source) {
                // Paper end - prioritize mc commands in function parsing
        """);
        source.replace("CommandNode/getRelevantNodes(StringReader)/literal", """
                    // Paper start - prioritize mc commands in function parsing
                    LiteralCommandNode<S> literal = null;
                    if (source instanceof CommandSourceStack css && css.source == net.minecraft.commands.CommandSource.NULL) {
                        if (!text.contains(":")) {
                            literal = this.literals.get("minecraft:" + text);
                        }
                    } else if (source instanceof CommandSourceStack css && css.source instanceof net.minecraft.world.level.BaseCommandBlock) {
                        if (css.getServer().server.getCommandBlockOverride(text) && !text.contains(":")) {
                            literal = this.literals.get("minecraft:" + text);
                        }
                    }
                    if (literal == null) {
                        literal = this.literals.get(text);
                    }
                    // Paper end - prioritize mc commands in function parsing
        """);
        source.insert("tail CommandNode", """
            // Paper start - Brigadier Command API
            public void clearAll() {
                this.children.clear();
                this.literals.clear();
                this.arguments.clear();
            }
            // Paper end - Brigadier Command API
        """);
    }
}
