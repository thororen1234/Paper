package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CustomFunctionData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.15.2 {
            "head CustomFunctionData/getCommandDispatcher()", "tail CustomFunctionData/getCommandDispatcher()",
            //?} else {
            /*"head CustomFunctionData/d()", "tail CustomFunctionData/d()",
            *///?}
            """
                return this.server.vanillaCommandDispatcher.a(); // CraftBukkit
        """);
        source.replace(
            //? if >= 1.14.4 {
            "before CustomFunctionData/a(CustomFunction, CommandListenerWrapper)/try [1/2]", "head CustomFunctionData/a(CustomFunction, CommandListenerWrapper)/block [5/12]",
            //?} else {
            /*"before CustomFunctionData/a(CustomFunction, CommandListenerWrapper)/try [1/2]", "head CustomFunctionData/a(CustomFunction, CommandListenerWrapper)/block [5/11]",
            *///?}
            """
                    try (co.aikar.timings.Timing timing = customfunction.getTiming().startTiming()) { // Paper
        """);
    }
}
