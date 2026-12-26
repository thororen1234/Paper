package io.papermc.paper.transforms.net.minecraft.commands.arguments.selector;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySelector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head EntitySelector/checkPermissions(CommandSourceStack)", "before EntitySelector/checkPermissions(CommandSourceStack)/throw",
        //? if >= 1.20.6 {
            """
                if (!source.bypassSelectorPermissions && (this.usesSelector && !source.hasPermission(2, "minecraft.command.selector"))) { // CraftBukkit // Paper - add bypass for selector perms
        """);
        //?} else if >= 1.20.4 {
        /*    """
                if (source.bypassSelectorPermissions || (this.usesSelector && !source.hasPermission(2, "minecraft.command.selector"))) { // CraftBukkit // Paper - add bypass for selector perms
        """);
        *///?} else {
        /*    """
                if (source.bypassSelectorPermissions || (this.usesSelector && !source.hasPermission(2, "minecraft.command.selector"))) { // CraftBukkit // Paper
        """);
        *///?}
    }
}
