package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandDebug implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head CommandDebug/execute(MinecraftServer, ICommandListener, String[])", """
                // CraftBukkit start - only allow use when enabled (so that no blank profile results occur)
                if (true) { // Paper
                    icommandlistener.sendMessage(new ChatComponentText("Use `/timings report'")); // Paper
                    return;
                }
                /*
                // CraftBukkit end
        """);
        source.replace("tail CommandDebug/d()/block [3/3]", "tail CommandDebug/d()", """
                }*/ // Paper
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
