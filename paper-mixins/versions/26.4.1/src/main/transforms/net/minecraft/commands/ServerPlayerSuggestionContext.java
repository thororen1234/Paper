package io.papermc.paper.transforms.net.minecraft.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerPlayerSuggestionContext implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ServerPlayerSuggestionContext/<init>(ServerPlayer)/access serverPlayer", """
            // Paper start - brigadier API - yield back command source stack for too wide suggestions and requirement blocks
                this(serverPlayer, serverPlayer.createCommandSourceStack());
            }
            private final CommandSourceStack legacyCommandSourceStack;

            @Override
            public CommandSourceStack legacyCommandSourceStack() {
                return legacyCommandSourceStack;
            }
            public ServerPlayerSuggestionContext(final ServerPlayer serverPlayer, final CommandSourceStack legacyCommandSourceStack) {
                this.legacyCommandSourceStack = legacyCommandSourceStack;
            // Paper end - brigadier API - yield back command source stack for too wide suggestions and requirement blocks
        """);
        source.replace("ServerPlayerSuggestionContext/onlinePlayerNames()/call of", """
                return !this.serverPlayer.getBukkitEntity().hasPermission("paper.bypass-visibility.tab-completion") ? this.server().getPlayerList().getPlayers().stream().filter(serverPlayer -> this.serverPlayer.getBukkitEntity().canSee(serverPlayer.getBukkitEntity())).map(serverPlayer -> serverPlayer.getGameProfile().name()).toList() : com.google.common.collect.Lists.newArrayList(this.server.getPlayerNames()); // Paper - Make CommandSourceStack respect hidden players
        """);
        source.insert("after ServerPlayerSuggestionContext/holderLookups()", """

            // Paper start - respect bukkit permissions
            @Override
            public boolean hasBukkitPermission(final String bukkitPermission) {
                return serverPlayer.getBukkitEntity().hasPermission(bukkitPermission);
            }

            @Override
            public boolean hasPermission(final net.minecraft.server.permissions.Permission permission, final String bukkitPermission) {
                final net.minecraft.server.level.ServerLevel level = serverPlayer.level();
                final net.minecraft.server.MinecraftServer server = level == null ? null : level.getServer();
                if (server != null && server.server.ignoreVanillaPermissions) {
                    return serverPlayer.getBukkitEntity().hasPermission(bukkitPermission);
                }

                return this.permissions().hasPermission(permission) || serverPlayer.getBukkitEntity().hasPermission(bukkitPermission);
            }
            // Paper end - respect bukkit permissions
        """);
    }
}
