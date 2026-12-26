package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerFunctionManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ServerFunctionManager/getDispatcher()", "tail ServerFunctionManager/getDispatcher()", """
                return this.server.getCommands().getDispatcher(); // CraftBukkit // Paper - Don't override command dispatcher
        """);
    }
}
