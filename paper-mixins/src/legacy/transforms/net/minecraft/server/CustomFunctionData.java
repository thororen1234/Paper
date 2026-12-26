package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CustomFunctionData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head CustomFunctionData/getCommandDispatcher()", "tail CustomFunctionData/getCommandDispatcher()", """
                return this.server.vanillaCommandDispatcher.a(); // CraftBukkit
        """);
        source.replace("before CustomFunctionData/a(CustomFunction, CommandListenerWrapper)/try [1/2]", "head CustomFunctionData/a(CustomFunction, CommandListenerWrapper)/block [5/12]", """
                    try (co.aikar.timings.Timing timing = customfunction.getTiming().startTiming()) { // Paper
        """);
    }
}
