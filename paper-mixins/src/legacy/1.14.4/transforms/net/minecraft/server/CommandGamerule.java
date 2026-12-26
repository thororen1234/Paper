package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandGamerule implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CommandGamerule/b(CommandContext<CommandListenerWrapper>, GameRules.GameRuleKey<T>)/t0", """
                T t0 = commandlistenerwrapper.getWorld().getGameRules().get(gamerules_gamerulekey); // CraftBukkit
        """);
        source.replace("head CommandGamerule/b(CommandListenerWrapper, GameRules.GameRuleKey<T>)", "after CommandGamerule/b(CommandListenerWrapper, GameRules.GameRuleKey<T>)/t0", """
                T t0 = commandlistenerwrapper.getWorld().getGameRules().get(gamerules_gamerulekey); // CraftBukkit
        """);
    }
}
