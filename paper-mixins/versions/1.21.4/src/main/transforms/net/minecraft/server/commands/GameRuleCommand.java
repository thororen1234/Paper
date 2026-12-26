package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameRuleCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before GameRuleCommand/setRule(CommandContext<CommandSourceStack>, GameRules.Key<T>)/rule", "after GameRuleCommand/setRule(CommandContext<CommandSourceStack>, GameRules.Key<T>)/call setFromArgument", """
                T rule = commandSourceStack.getLevel().getGameRules().getRule(gameRule); // CraftBukkit
                rule.setFromArgument(source, "value", gameRule); // Paper - Add WorldGameRuleChangeEvent
        """);
        source.replace("head GameRuleCommand/queryRule(CommandSourceStack, GameRules.Key<T>)", "after GameRuleCommand/queryRule(CommandSourceStack, GameRules.Key<T>)/rule", """
                T rule = source.getLevel().getGameRules().getRule(gameRule); // CraftBukkit
        """);
    }
}
