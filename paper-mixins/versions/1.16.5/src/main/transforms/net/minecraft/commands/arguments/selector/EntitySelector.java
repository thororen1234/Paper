package io.papermc.paper.transforms.net.minecraft.commands.arguments.selector;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySelector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head EntitySelector/e(CommandListenerWrapper)", "before EntitySelector/e(CommandListenerWrapper)/throw", """
                if (this.checkPermissions && !commandlistenerwrapper.hasPermission(2, "minecraft.command.selector")) { // CraftBukkit
        """);
    }
}
