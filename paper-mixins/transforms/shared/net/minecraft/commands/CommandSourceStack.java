package io.papermc.paper.transforms.net.minecraft.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandSourceStack implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("CommandSourceStack/parameterized_type", """
            public class CommandSourceStack implements SharedSuggestionProvider, ExecutionCommandSource<CommandSourceStack>, io.papermc.paper.command.brigadier.PaperCommandSourceStack { // Paper - Brigadier API
            """);
        } else {
            source.replace("CommandSourceStack/parameterized_type", """
            public class CommandSourceStack implements ExecutionCommandSource<CommandSourceStack>, PermissionSetSupplier, io.papermc.paper.command.brigadier.PaperCommandSourceStack { // Paper - Brigadier API
            """);
        }
        source.insert("after CommandSourceStack/chatMessageChainer", """
            public boolean bypassSelectorPermissions = false; // Paper - add bypass for selector permissions
        """);
        source.insert("before CommandSourceStack/withRotation(Vec2)", """
            // Paper start - Expose 'with' functions from the CommandSourceStack
            @Override
            public CommandSourceStack withLocation(org.bukkit.Location location) {
                return this.getLocation().equals(location)
                    ? this
                    : new CommandSourceStack(
                    this.source,
                    new Vec3(location.x(), location.y(), location.z()),
                    new Vec2(location.getPitch(), location.getYaw()),
                    ((org.bukkit.craftbukkit.CraftWorld) location.getWorld()).getHandle(),
                    this.permissions,
                    this.namesProvider,
                    this.server,
                    this.entity,
                    this.silent,
                    this.resultCallback,
                    this.anchor,
                    this.signingContext,
                    this.chatMessageChainer
                );
            }
            // Paper end - Expose 'with' functions from the CommandSourceStack

        """);
        if (source.version().equals("26.3")) {
            source.insert("before CommandSourceStack/getPosition()", """
                // Paper start - Fix permission levels for command blocks
                private boolean forceRespectPermissionLevel() {
                    return this.source == CommandSource.NULL || (this.source instanceof final net.minecraft.world.level.BaseCommandBlock commandBlock && commandBlock.getLevel().paperConfig().commandBlocks.forceFollowPermLevel);
                }
                // Paper end - Fix permission levels for command blocks

                // CraftBukkit start
                public boolean hasPermission(net.minecraft.server.permissions.Permission permission, String bukkitPermission) {
                    // Paper start - Fix permission levels for command blocks
                    final java.util.function.BooleanSupplier hasBukkitPerm = () -> this.source == CommandSource.NULL /*treat NULL as having all bukkit perms*/ || this.getBukkitSender().hasPermission(bukkitPermission); // lazily check bukkit perms to the benefit of custom permission setups
                    // if the server is null, we must check the vanilla perm level system
                    // if ignoreVanillaPermissions is true, we can skip vanilla perms and just run the bukkit perm check
                    //noinspection ConstantValue
                    if (this.getServer() == null || !this.getServer().server.ignoreVanillaPermissions) { // server & level are null for command function loading
                        final boolean hasPermLevel = this.permissions.hasPermission(permission);
                        if (this.forceRespectPermissionLevel()) { // NULL CommandSource and command blocks (if setting is enabled) should always pass the vanilla perm check
                            return hasPermLevel && hasBukkitPerm.getAsBoolean();
                        } else { // otherwise check vanilla perm first then bukkit perm, matching upstream behavior
                            return hasPermLevel || hasBukkitPerm.getAsBoolean();
                        }
                    }
                    return hasBukkitPerm.getAsBoolean();
                    // Paper end - Fix permission levels for command blocks
                }
                // CraftBukkit end

            """);
            source.replace("CommandSourceStack/broadcastToAdmins(Component)/call isOp", """
                            if (player.commandSource() != this.source && player.getBukkitEntity().hasPermission("minecraft.admin.command_feedback")) { // CraftBukkit
            """);
            source.replace("CommandSourceStack/broadcastToAdmins(Component)/access LOG_ADMIN_COMMANDS", """
                    if (this.source != this.server && gameRules.get(GameRules.LOG_ADMIN_COMMANDS) && (!org.spigotmc.SpigotConfig.silentCommandBlocks || !(this.source instanceof net.minecraft.world.level.BaseCommandBlock.CloseableCommandBlockSource))) { // Spigot // Paper - Fix spigot config silentCommandBlocks filtering player commands
            """);
        } else {
            source.insert("before CommandSourceStack/getPosition()", """
                // Paper start - Fix permission levels for command blocks
                private boolean forceRespectPermissionLevel() {
                    return this.source == CommandSource.NULL || (this.source instanceof final net.minecraft.world.level.BaseCommandBlock commandBlock && commandBlock.getLevel().paperConfig().commandBlocks.forceFollowPermLevel);
                }
                // Paper end - Fix permission levels for command blocks

                // CraftBukkit start
                @Override
                public boolean hasPermission(net.minecraft.server.permissions.Permission permission, String bukkitPermission) {
                    // Paper start - Fix permission levels for command blocks
                    final java.util.function.BooleanSupplier hasBukkitPerm = () -> this.source == CommandSource.NULL /*treat NULL as having all bukkit perms*/ || this.getBukkitSender().hasPermission(bukkitPermission); // lazily check bukkit perms to the benefit of custom permission setups
                    // if the server is null, we must check the vanilla perm level system
                    // if ignoreVanillaPermissions is true, we can skip vanilla perms and just run the bukkit perm check
                    //noinspection ConstantValue
                    if (this.getServer() == null || !this.getServer().server.ignoreVanillaPermissions) { // server & level are null for command function loading
                        final boolean hasPermLevel = this.permissions.hasPermission(permission);
                        if (this.forceRespectPermissionLevel()) { // NULL CommandSource and command blocks (if setting is enabled) should always pass the vanilla perm check
                            return hasPermLevel && hasBukkitPerm.getAsBoolean();
                        } else { // otherwise check vanilla perm first then bukkit perm, matching upstream behavior
                            return hasPermLevel || hasBukkitPerm.getAsBoolean();
                        }
                    }
                    return hasBukkitPerm.getAsBoolean();
                    // Paper end - Fix permission levels for command blocks
                }

                @Override
                public boolean hasBukkitPermission(final String bukkitPermission) {
                    return this.getBukkitSender().hasPermission(bukkitPermission);
                }
                // CraftBukkit end

            """);
            source.replace("CommandSourceStack/sendSuccessAsServer(MinecraftServer, Supplier<Component>, boolean)/call sendSuccess", """
                    server.createCommandSourceStack().sendSuccess(server, server, false, () -> MinecraftServer.SERVER_COMMAND_SENDER_NAME, messageSupplier, broadcast); // Paper - per level gamerules
            """);
            source.replace("CommandSourceStack/sendSuccess(MinecraftServer, CommandSource, boolean, Supplier<Component>, Supplier<Component>, boolean)/modifiers [1/7]", """
                public void sendSuccess( // Paper - per level gamerules
            """);
            source.replace("CommandSourceStack/broadcastToAdmins(MinecraftServer, CommandSource, Component, Component)/server", """
                private void broadcastToAdmins(final MinecraftServer server, final CommandSource source, final Component displayName, final Component message) { // Paper - per level gamerules
            """);
            source.replace("CommandSourceStack/broadcastToAdmins(MinecraftServer, CommandSource, Component, Component)/call getGameRules", """
                    GameRules gameRules = level.getGameRules(); // Paper - per level gamerules
            """);
            source.replace("CommandSourceStack/broadcastToAdmins(MinecraftServer, CommandSource, Component, Component)/call isOp", """
                            if (player.commandSource() != source && player.getBukkitEntity().hasPermission("minecraft.admin.command_feedback")) { // CraftBukkit
            """);
            source.replace("CommandSourceStack/broadcastToAdmins(MinecraftServer, CommandSource, Component, Component)/access LOG_ADMIN_COMMANDS", """
                    if (source != server && gameRules.get(GameRules.LOG_ADMIN_COMMANDS) && (!io.papermc.paper.configuration.GlobalConfiguration.get().commands.silentCommandBlockConsole || !(source instanceof net.minecraft.world.level.BaseCommandBlock.CloseableCommandBlockSource))) { // Spigot // Paper - Fix spigot config silentCommandBlocks filtering player commands
            """);
        }
        source.insert("before CommandSourceStack/sendFailure(Component)/call acceptsFailure", """
                // Paper start - Add UnknownCommandEvent
                this.sendFailure(message, true);
            }
            public void sendFailure(final Component message, final boolean withStyle) {
                // Paper end - Add UnknownCommandEvent
        """);
        source.replace("CommandSourceStack/sendFailure(Component)/call empty", """
                    this.source.sendSystemMessage(withStyle ? Component.empty().append(message).withStyle(ChatFormatting.RED) : message); // Paper - Add UnknownCommandEvent
        """);
        if (source.version().equals("26.3")) {
            source.replace("CommandSourceStack/getOnlinePlayerNames()/call newArrayList", """
                    return this.entity instanceof ServerPlayer sourcePlayer && !sourcePlayer.getBukkitEntity().hasPermission("paper.bypass-visibility.tab-completion") ? this.getServer().getPlayerList().getPlayers().stream().filter(serverPlayer -> sourcePlayer.getBukkitEntity().canSee(serverPlayer.getBukkitEntity())).map(serverPlayer -> serverPlayer.getGameProfile().name()).toList() : Lists.newArrayList(this.server.getPlayerNames()); // Paper - Make CommandSourceStack respect hidden players
            """);
            source.insert("after CommandSourceStack/NamesProvider", """

                // Paper start
                @Override
                public CommandSourceStack getHandle() {
                    return this;
                }
                // Paper end
                // CraftBukkit start
                public org.bukkit.command.CommandSender getBukkitSender() {
                    return this.source.getBukkitSender(this);
                }
                // CraftBukkit end
            """);
        } else {
            source.insert("after CommandSourceStack/NamesProvider", """

                // Paper start
                @Override
                public CommandSourceStack getHandle() {
                    return this;
                }
                // Paper end
                // CraftBukkit start
                public org.bukkit.command.CommandSender getBukkitSender() {
                    return this.source.getBukkitSender(this);
                }
                // CraftBukkit end

                // Paper start - brigadier API - yield back command source stack for too wide suggestions and requirement blocks
                @Override
                public CommandSourceStack legacyCommandSourceStack() {
                    return this;
                }
                // Paper end - brigadier API - yield back command source stack for too wide suggestions and requirement blocks
            """);
        }
    }
}
