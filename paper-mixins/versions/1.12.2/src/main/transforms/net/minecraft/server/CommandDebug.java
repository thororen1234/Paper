package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandDebug implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head CommandDebug/execute(MinecraftServer, ICommandListener, String[])", """
                // CraftBukkit start - only allow use when enabled (so that no blank profile results occur)
                if (!minecraftserver.methodProfiler.ENABLED) {
                    icommandlistener.sendMessage(new ChatComponentText("Vanilla debug profiling is disabled."));
                    icommandlistener.sendMessage(new ChatComponentText("To enable, restart the server with `-DenableDebugMethodProfiler=true' before `-jar'."));
                    icommandlistener.sendMessage(new ChatComponentText("Use `/timings' for plugin timings."));
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("head CommandDebug/tabComplete(MinecraftServer, ICommandListener, String[], BlockPosition)", "tail CommandDebug/tabComplete(MinecraftServer, ICommandListener, String[], BlockPosition)", """
                return astring.length == 1 ? a(astring, new String[] { "start", "stop"}) : Collections.<String>emptyList(); // CraftBukkit - decompile error
        """);
        source.insert("tail CommandDebug", """

            // CraftBukkit start - fix decompile error
            @Override
            public int compareTo(ICommand o) {
                return a((ICommand) o);
            }
            // CraftBukkit end
        """);
    }
}
