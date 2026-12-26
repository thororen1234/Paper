package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DebugCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DebugCommand/Tracer/close()", """
                // Paper start
                @Override
                public org.bukkit.command.CommandSender getBukkitSender(final CommandSourceStack wrapper) {
                    throw new UnsupportedOperationException();
                }
                // Paper end

        """);
    }
}
