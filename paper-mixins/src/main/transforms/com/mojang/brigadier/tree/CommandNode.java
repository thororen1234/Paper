package io.papermc.paper.transforms.com.mojang.brigadier.tree;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandNode implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CommandNode/requirement", "    public Predicate<S> requirement; // Paper - public-f\n");
        source.insert("after CommandNode/command", """
            public CommandNode<S> clientNode; // Paper - Brigadier API
            public CommandNode<io.papermc.paper.command.brigadier.CommandSourceStack> unwrappedCached = null; // Paper - Brigadier Command API
            public CommandNode<io.papermc.paper.command.brigadier.CommandSourceStack> wrappedCached = null; // Paper - Brigadier Command API
            public io.papermc.paper.command.brigadier.APICommandMeta apiCommandMeta; // Paper - Brigadier Command API
            // CraftBukkit start
            public void removeCommand(String name) {
                this.children.remove(name);
                this.literals.remove(name);
                this.arguments.remove(name);
            }
            // CraftBukkit end
        """);
        source.insert("before CommandNode/getRelevantNodes(StringReader)/call size", """
            // Paper start - prioritize mc commands in function parsing
                return this.getRelevantNodes(input, null);
            }
            @org.jetbrains.annotations.ApiStatus.Internal
            public Collection<? extends CommandNode<S>> getRelevantNodes(final StringReader input, final Object source) {
             // Paper end - prioritize mc commands in function parsing
        """);
        source.replace("CommandNode/getRelevantNodes(StringReader)/call get", """
                    // Paper start - prioritize mc commands in function parsing
                    LiteralCommandNode<S> literal = null;
                    if (source instanceof net.minecraft.commands.CommandSourceStack css && css.source == net.minecraft.commands.CommandSource.NULL) {
                        if (!text.contains(":")) {
                            literal = this.literals.get("minecraft:" + text);
                        }
                    } else if (source instanceof net.minecraft.commands.CommandSourceStack css && css.source instanceof net.minecraft.world.level.BaseCommandBlock.CloseableCommandBlockSource) {
                        if (css.getServer().server.getCommandBlockOverride(text) && !text.contains(":")) {
                            literal = this.literals.get("minecraft:" + text);
                        }
                    }
                    if (literal == null) {
                        literal = this.literals.get(text);
                    }
                    // Paper end - prioritize mc commands in function parsing
        """);
        source.insert("after CommandNode/getExamples()", """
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
