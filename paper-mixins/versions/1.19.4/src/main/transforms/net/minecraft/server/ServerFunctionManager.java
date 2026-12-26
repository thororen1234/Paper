package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerFunctionManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ServerFunctionManager/execute(CommandFunction, CommandSourceStack, ServerFunctionManager.TraceCallbacks)/try", "before ServerFunctionManager/execute(CommandFunction, CommandSourceStack, ServerFunctionManager.TraceCallbacks)/new ServerFunctionManager.ExecutionContext", """
                    try (co.aikar.timings.Timing timing = function.getTiming().startTiming()) { // Paper
        """);
    }
}
