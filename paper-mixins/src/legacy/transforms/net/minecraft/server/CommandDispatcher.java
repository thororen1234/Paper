package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandDispatcher implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CommandDispatcher/a(ICommandListener, ICommand, int, String, Object[])/if [5/7]", "head CommandDispatcher/a(ICommandListener, ICommand, int, String, Object[])/block [7/9]", """
                if (icommandlistener != minecraftserver && minecraftserver.worldServer[0].getGameRules().getBoolean("logAdminCommands") && !org.spigotmc.SpigotConfig.silentCommandBlocks) { // Spigot
        """);
    }
}
