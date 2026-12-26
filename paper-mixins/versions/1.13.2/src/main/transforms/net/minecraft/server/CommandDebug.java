package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandDebug implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head CommandDebug/a(CommandListenerWrapper)", """
                // CraftBukkit start - only allow use when enabled (so that no blank profile results occur)
                if (!commandlistenerwrapper.getServer().methodProfiler.ENABLED) {
                    commandlistenerwrapper.sendFailureMessage(new ChatComponentText("Vanilla debug profiling is disabled."));
                    commandlistenerwrapper.sendFailureMessage(new ChatComponentText("To enable, restart the server with `-DenableDebugMethodProfiler=true' before `-jar'."));
                    commandlistenerwrapper.sendFailureMessage(new ChatComponentText("Use `/timings' for plugin timings."));
                    return 0;
                }
                // CraftBukkit end
        """);
        source.insert("head CommandDebug/b(CommandListenerWrapper)", """
                // CraftBukkit start - only allow use when enabled (so that no blank profile results occur)
                if (!commandlistenerwrapper.getServer().methodProfiler.ENABLED) {
                    commandlistenerwrapper.sendFailureMessage(new ChatComponentText("Vanilla debug profiling is disabled."));
                    commandlistenerwrapper.sendFailureMessage(new ChatComponentText("To enable, restart the server with `-DenableDebugMethodProfiler=true' before `-jar'."));
                    commandlistenerwrapper.sendFailureMessage(new ChatComponentText("Use `/timings' for plugin timings."));
                    return 0;
                }
                // CraftBukkit end
        """);
    }
}
