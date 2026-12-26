package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameRuleCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.19.4 {
            "before GameRuleCommand/setRule(CommandContext<CommandSourceStack>, GameRules.Key<T>)/call setFromArgument", "before GameRuleCommand/setRule(CommandContext<CommandSourceStack>, GameRules.Key<T>)/call getId",
            //?} else {
            /*"before GameRuleCommand/setRule(CommandContext<CommandSourceStack>, GameRules.Key<T>)/call setFromArgument", "before GameRuleCommand/setRule(CommandContext<CommandSourceStack>, GameRules.Key<T>)/new_array",
            *///?}
            """
                t0.setFromArgument(context, "value", key); // Paper
        """);
    }
}
