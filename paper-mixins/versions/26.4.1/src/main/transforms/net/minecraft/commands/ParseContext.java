package io.papermc.paper.transforms.net.minecraft.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ParseContext implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ParseContext/allowsSelectors()/call permissions", """
                if (this instanceof net.minecraft.commands.CommandSourceStack stack && stack.bypassSelectorPermissions) return true; // Paper - Fix EntityArgument permissions
                return this.hasPermission(Permissions.COMMANDS_ENTITY_SELECTORS, "minecraft.command.selector"); // Paper - Fix EntityArgument permissions
        """);
        source.insert("after ParseContext/of(CommandSourceStack)/access Provider", """
                    , sender // Paper - brigadier API - yield back command source stack for too wide suggestions and requirement blocks
        """);
        source.insert("after ParseContext/of(ServerPlayer)/access Provider", """
                    , sender.createCommandSourceStack() // Paper - brigadier API - yield back command source stack for too wide suggestions and requirement blocks
        """);
        source.insert("before ParseContext/Simple/use ParseContext", """
                , CommandSourceStack legacyCommandSourceStack // Paper - brigadier API - yield back command source stack for too wide suggestions and requirement blocks
        """);
        source.insert("before ParseContext/Simple/getOrCreateValidationWrapper(Holder<T>, ContextKeySet)", """
                // Paper start - respect bukkit permissions
                @Override
                public boolean hasPermission(final net.minecraft.server.permissions.Permission permission, final String bukkitPermission) {
                    return this.legacyCommandSourceStack.hasPermission(permission, bukkitPermission);
                }

                @Override
                public boolean hasBukkitPermission(final String bukkitPermission) {
                    return this.legacyCommandSourceStack.hasBukkitPermission(bukkitPermission);
                }
                // Paper end - respect bukkit permissions
        """);
    }
}
