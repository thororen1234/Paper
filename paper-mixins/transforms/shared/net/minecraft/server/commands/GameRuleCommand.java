package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameRuleCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("GameRuleCommand/setRule(CommandContext<CommandSourceStack>, GameRule<T>)/call set", """
                value = org.bukkit.craftbukkit.event.CraftEventFactory.handleGameRuleSet(gameRule, value, source.getLevel(), source.getBukkitSender()).value(); // Paper - per-world game rules and event
        """);
    }
}
