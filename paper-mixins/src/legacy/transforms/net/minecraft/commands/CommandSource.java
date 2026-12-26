package io.papermc.paper.transforms.net.minecraft.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandSource implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head CommandSource/anonymous/getBukkitSender(CommandSourceStack)/block", "tail CommandSource/anonymous/getBukkitSender(CommandSourceStack)", """
                    return io.papermc.paper.brigadier.NullCommandSender.INSTANCE; // Paper - expose a no-op CommandSender
        """);
    }
}
