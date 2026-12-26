package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameRuleCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "GameRuleCommand/setRule(CommandContext<CommandSourceStack>, GameRules.Key<T>)/call setFromArgument",
            //?} else {
            /*"before GameRuleCommand/setRule(CommandContext<CommandSourceStack>, GameRules.Key<T>)/call setFromArgument", "before GameRuleCommand/setRule(CommandContext<CommandSourceStack>, GameRules.Key<T>)/call sendSuccess",
            *///?}
            """
                t0.setFromArgument(context, "value", key); // Paper - Add WorldGameRuleChangeEvent
        """);
    }
}
