package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandSchedule implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CommandSchedule/call b", """
                return ICompletionProvider.b((Iterable) ((CommandListenerWrapper) commandcontext.getSource()).getWorld().worldDataServer.H().u().a(), suggestionsbuilder); // Paper
        """);
        source.replace("CommandSchedule/a(CommandListenerWrapper, Pair<MinecraftKey, Either<CustomFunction, Tag<CustomFunction>>>, int, boolean)/call u", """
                    CustomFunctionCallbackTimerQueue<MinecraftServer> customfunctioncallbacktimerqueue = commandlistenerwrapper.getWorld().worldDataServer.H().u(); // Paper
        """);
        source.replace("head CommandSchedule/a(CommandListenerWrapper, String)", "after CommandSchedule/a(CommandListenerWrapper, String)/i", """
                int i = commandlistenerwrapper.getWorld().worldDataServer.H().u().a(s); // Paper
        """);
    }
}
