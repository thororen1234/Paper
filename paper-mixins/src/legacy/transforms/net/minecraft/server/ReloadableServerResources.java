package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ReloadableServerResources implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.3 {
        source.insert("before ReloadableServerResources/<init>(LayeredRegistryAccess<RegistryLayer>, HolderLookup.Provider, FeatureFlagSet, Commands.CommandSelection, List<Registry.PendingTags<?>>, int)/access advancements", """
                io.papermc.paper.command.brigadier.PaperCommands.INSTANCE.setDispatcher(this.commands, CommandBuildContext.simple(registries, enabledFeatures)); // Paper - Brigadier Command API
        """);
        source.insert("before ReloadableServerResources/loadResources(ResourceManager, LayeredRegistryAccess<RegistryLayer>, List<Registry.PendingTags<?>>, FeatureFlagSet, Commands.CommandSelection, int, Executor, Executor)/call done",
        //?} else {
        /*source.insert("after ReloadableServerResources/<init>(RegistryAccess.Frozen, FeatureFlagSet, Commands.CommandSelection, int)/call simple", """
                io.papermc.paper.command.brigadier.PaperCommands.INSTANCE.setDispatcher(this.commands, CommandBuildContext.simple(this.registryLookup, enabledFeatures)); // Paper - Brigadier Command API
        """);
        source.insert("before ReloadableServerResources/loadResources(ResourceManager, LayeredRegistryAccess<RegistryLayer>, FeatureFlagSet, Commands.CommandSelection, int, Executor, Executor)/call done",
        *///?}
            """
                            // Paper start - call commands event for bootstraps
                            //noinspection ConstantValue
                            io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner.INSTANCE.callReloadableRegistrarEvent(
                                io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents.COMMANDS,
                                io.papermc.paper.command.brigadier.PaperCommands.INSTANCE,
                                io.papermc.paper.plugin.bootstrap.BootstrapContext.class,
                                MinecraftServer.getServer() == null ? io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.INITIAL : io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.RELOAD);
                            // Paper end - call commands event
        """);
    }
}
