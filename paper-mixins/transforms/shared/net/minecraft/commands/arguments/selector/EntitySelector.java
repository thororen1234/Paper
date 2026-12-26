package io.papermc.paper.transforms.net.minecraft.commands.arguments.selector;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySelector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EntitySelector/anonymous/errorMessage(String, CommandSyntaxException)/call getMessage", """
                        return "Invalid selector component"; // Paper - limit selector error message
        """);
        if (source.version().equals("26.3")) {
            source.replace("EntitySelector/checkPermissions(CommandSourceStack)/call permissions", """
                    if (!sender.bypassSelectorPermissions && this.usesSelector && !sender.hasPermission(Permissions.COMMANDS_ENTITY_SELECTORS, "minecraft.command.selector")) { // CraftBukkit // Paper - add bypass for selector perms
            """);
        } else {
            source.replace("EntitySelector/checkPermissions(PermissionSetSupplier)/call permissions", """
                    if (this.usesSelector && !(sender instanceof CommandSourceStack stack && stack.bypassSelectorPermissions) && !sender.hasPermission(Permissions.COMMANDS_ENTITY_SELECTORS, "minecraft.command.selector")) { // Paper - add bypass for selector perms
            """);
        }
    }
}
