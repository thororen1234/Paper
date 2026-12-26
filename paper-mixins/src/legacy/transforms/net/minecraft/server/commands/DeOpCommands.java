package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DeOpCommands implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DeOpCommands/deopPlayers(CommandSourceStack, Collection<GameProfile>)/call next",
        //? if >= 1.20.4 {
            """
                        source.sendSuccess(() -> Component.translatable("commands.deop.success", gameProfile.getName()), true); // Paper - fixes MC-253721
        """);
        //?} else {
        /*    """
                        source.sendSuccess(Component.translatable("commands.deop.success", gameProfile.getName()), true); // Paper - fixes MC-253721
        """);
        *///?}
    }
}
