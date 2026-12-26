package io.papermc.paper.transforms.com.mojang.brigadier.exceptions;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandSyntaxException implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CommandSyntaxException", "head CommandSyntaxException", """
        public class CommandSyntaxException extends Exception implements net.kyori.adventure.util.ComponentMessageThrowable { // Paper
        """);
        source.insert("tail CommandSyntaxException", """

            // Paper start
            @Override
            public @org.jetbrains.annotations.Nullable net.kyori.adventure.text.Component componentMessage() {
                return io.papermc.paper.brigadier.PaperBrigadier.componentFromMessage(this.message);
            }
            // Paper end
        """);
    }
}
