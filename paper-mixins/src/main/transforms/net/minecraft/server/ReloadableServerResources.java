package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ReloadableServerResources implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("ReloadableServerResources/<init>(ReloadableServerRegistries.LoadResult, FeatureFlagSet, Commands.CommandSelection, List<Registry.PendingTags<?>>, PermissionSet, List<DataComponentInitializers.PendingComponents<?>>)/call simple", """
                    this.commands = new Commands(commandSelection, CommandBuildContext.simple(loadingContext.lookupWithUpdatedTags(), enabledFeatures), true); // Paper - Brigadier Command API - use modern alias registration
                    io.papermc.paper.command.brigadier.PaperCommands.INSTANCE.setDispatcher(this.commands, CommandBuildContext.simple(loadingContext.lookupWithUpdatedTags(), enabledFeatures)); // Paper - Brigadier Command API
                    io.papermc.paper.command.PaperCommands.registerCommands(); // Paper
            """);
        } else {
            source.replace("ReloadableServerResources/<init>(ReloadableServerRegistries.LoadResult, FeatureFlagSet, Commands.CommandSelection, List<Registry.PendingTags<?>>, PermissionSet, List<DataComponentInitializers.PendingComponents<?>>)/call simple", """
                    // Paper - Brigadier Command API
                    this.commands = Commands.createVanilla(commandSelection, CommandBuildContext.simple(enabledFeatures), true); // Use full copies for minecraft namespace
                    io.papermc.paper.command.brigadier.PaperCommands.INSTANCE.setDispatcher(
                        this.commands.upstreamDispatcher,
                        CommandBuildContext.simple(enabledFeatures)
                    );
                    io.papermc.paper.command.PaperCommands.registerCommands();
                    // Paper - Brigadier Command API - use modern alias registration
            """);
        }
        source.insert("after ReloadableServerResources/loadResources(ResourceManager, LayeredRegistryAccess<RegistryLayer>, List<Registry.PendingTags<?>>, FeatureFlagSet, Commands.CommandSelection, PermissionSet, Executor, Executor)/mainThreadExecutor", """
                , final io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause cause // Paper - add registrar event cause
        """);
        source.replace("ReloadableServerResources/loadResources(ResourceManager, LayeredRegistryAccess<RegistryLayer>, List<Registry.PendingTags<?>>, FeatureFlagSet, Commands.CommandSelection, PermissionSet, Executor, Executor)/call reload", """
                return ReloadableServerRegistries.reload(contextLayers, updatedContextTags, resourceManager, backgroundExecutor, cause) // Paper - tag lifecycle - add registrar event cause
        """);
        source.insert("before ReloadableServerResources/loadResources(ResourceManager, LayeredRegistryAccess<RegistryLayer>, List<Registry.PendingTags<?>>, FeatureFlagSet, Commands.CommandSelection, PermissionSet, Executor, Executor)/call done", """
                                    // Paper start - call commands event for bootstraps
                                    io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner.INSTANCE.callReloadableRegistrarEvent(
                                        io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents.COMMANDS,
                                        io.papermc.paper.command.brigadier.PaperCommands.INSTANCE,
                                        io.papermc.paper.plugin.bootstrap.BootstrapContext.class,
                                        cause);
                                    // Paper end - call commands event
        """);
    }
}
