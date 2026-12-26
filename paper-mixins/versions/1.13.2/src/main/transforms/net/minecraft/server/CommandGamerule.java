package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandGamerule implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head CommandGamerule/a(CommandListenerWrapper, String, CommandContext<CommandListenerWrapper>)", "after CommandGamerule/a(CommandListenerWrapper, String, CommandContext<CommandListenerWrapper>)/call get", """
                GameRules.GameRuleValue gamerules_gamerulevalue = commandlistenerwrapper.getWorld().getGameRules().get(s); // CraftBukkit
        """);
        source.replace("head CommandGamerule/a(CommandListenerWrapper, String)", "after CommandGamerule/a(CommandListenerWrapper, String)/call get", """
                GameRules.GameRuleValue gamerules_gamerulevalue = commandlistenerwrapper.getWorld().getGameRules().get(s); // CraftBukkit
        """);
    }
}
