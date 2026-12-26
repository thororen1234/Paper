package io.papermc.paper.transforms.net.minecraft.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Commands implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access game", """
        import net.minecraft.server.MinecraftServer;
        """);
        source.insert("before Commands/<init>(Commands.CommandSelection)/collection", """
                // Paper start
                for (final CommandNode<CommandSourceStack> node : this.dispatcher.getRoot().getChildren()) {
                    if (node.getRequirement() == com.mojang.brigadier.builder.ArgumentBuilder.<CommandSourceStack>defaultRequirement()) {
                        node.requirement = stack -> stack.source == CommandSource.NULL || stack.getBukkitSender().hasPermission(org.bukkit.craftbukkit.command.VanillaCommandWrapper.getPermission(node));
                    }
                }
                // Paper end
        """);
        source.insert("after Commands/dispatchServerCommand(CommandSourceStack, String)/args", """
                if (args.length == 0) return 0; // Paper - empty commands shall not be dispatched
        """);
        source.replace("head Commands/sendCommands(ServerPlayer)", "after Commands/sendCommands(ServerPlayer)/return", """
                // Paper start - Send empty commands if tab completion is disabled
                if ( org.spigotmc.SpigotConfig.tabComplete < 0 ) { //return; // Spigot
                    player.connection.send(new ClientboundCommandsPacket(new RootCommandNode<>()));
                    return;
                }
                // Paper end
        """);
        source.insert("before Commands/sendCommands(ServerPlayer)/map", """
                // Paper start - Async command map building
                net.minecraft.server.MCUtil.scheduleAsyncTask(() -> this.sendAsync(player));
            }

            private void sendAsync(ServerPlayer player) {
                // Paper end - Async command map building
        """);
        source.insert("after Commands/sendCommands(ServerPlayer)/block [2/4]", """
                // Paper start - Async command map building
                new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendCommandsEvent<CommandSourceStack>(player.getBukkitEntity(), (RootCommandNode) rootcommandnode, false).callEvent(); // Paper
                MinecraftServer.getServer().execute(() -> {
                   runSync(player, bukkit, rootcommandnode);
                });
            }
        """);
        source.insert("before Commands/sendCommands(ServerPlayer)/event", """
            private void runSync(ServerPlayer player, Collection<String> bukkit, RootCommandNode<SharedSuggestionProvider> rootcommandnode) {
                // Paper end - Async command map building
                new com.destroystokyo.paper.event.brigadier.AsyncPlayerSendCommandsEvent<CommandSourceStack>(player.getBukkitEntity(), (RootCommandNode) rootcommandnode, false).callEvent(); // Paper
        """);
        //? if >= 1.18.2 {
        source.insert("before Commands/fillUsableCommands(CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>, CommandSourceStack, Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>>)/while_loop", """
                boolean registeredAskServerSuggestionsForTree = false; // Paper - tell clients to ask server for suggestions for EntityArguments
        """);
        source.insert("after Commands/fillUsableCommands(CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>, CommandSourceStack, Map<CommandNode<CommandSourceStack>, CommandNode<SharedSuggestionProvider>>)/call suggests", """
                                // Paper start - tell clients to ask server for suggestions for EntityArguments
                                registeredAskServerSuggestionsForTree = requiredargumentbuilder.getSuggestionsProvider() == net.minecraft.commands.synchronization.SuggestionProviders.ASK_SERVER;
                            } else if (com.destroystokyo.paper.PaperConfig.fixTargetSelectorTagCompletion && !registeredAskServerSuggestionsForTree && requiredargumentbuilder.getType() instanceof net.minecraft.commands.arguments.EntityArgument) {
                                requiredargumentbuilder.suggests(requiredargumentbuilder.getType()::listSuggestions);
                                registeredAskServerSuggestionsForTree = true; // You can only
                                // Paper end - tell clients to ask server for suggestions for EntityArguments
        """);
        //?}
    }
}
