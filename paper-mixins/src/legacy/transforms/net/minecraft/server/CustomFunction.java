package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CustomFunction implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CustomFunction/use MinecraftKey", """
            // Paper start
            public co.aikar.timings.Timing timing;
            public co.aikar.timings.Timing getTiming() {
                if (timing == null) {
                    timing = co.aikar.timings.MinecraftTimings.getCommandFunctionTiming(this);
                }
                return timing;
            }
            // Paper end
        """);
        source.insert("before CustomFunction/a()", """
            public MinecraftKey getMinecraftKey() { return this.a(); } // Paper - OBFHELPER
        """);
        //? if >= 1.15.2 {
        source.replace("CustomFunction/a(MinecraftKey, CustomFunctionData, List<String>)/call g", """
                            ParseResults<CommandListenerWrapper> parseresults = customfunctiondata.getCommandDispatcher().parse(stringreader, customfunctiondata.g()); // CraftBukkit
        """);
        //?} else if >= 1.14.4 {
        /*source.replace("CustomFunction/a(MinecraftKey, CustomFunctionData, List<String>)/call a", """
                            ParseResults<CommandListenerWrapper> parseresults = customfunctiondata.d().parse(stringreader, customfunctiondata.g()); // CraftBukkit
        """);
        *///?} else {
        /*source.replace("CustomFunction/a(MinecraftKey, CustomFunctionData, List<String>)/call a", """
                            ParseResults<CommandListenerWrapper> parseresults = customfunctiondata.d().parse(stringreader, customfunctiondata.f()); // CraftBukkit
        """);
        *///?}
    }
}
