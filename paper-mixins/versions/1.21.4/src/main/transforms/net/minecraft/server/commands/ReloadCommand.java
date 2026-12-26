package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ReloadCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ReloadCommand/reloadPacks(Collection<String>, CommandSourceStack)", "after ReloadCommand/reloadPacks(Collection<String>, CommandSourceStack)/throwable", """
                source.getServer().reloadResources(selectedIds, io.papermc.paper.event.server.ServerResourcesReloadedEvent.Cause.COMMAND).exceptionally(throwable -> { // Paper - Add ServerResourcesReloadedEvent
        """);
        source.insert("before ReloadCommand/register(CommandDispatcher<CommandSourceStack>)", """
            // CraftBukkit start
            public static void reload(MinecraftServer server) {
                PackRepository packRepository = server.getPackRepository();
                WorldData worldData = server.getWorldData();
                Collection<String> selectedIds = packRepository.getSelectedIds();
                Collection<String> collection = discoverNewPacks(packRepository, worldData, selectedIds);
                server.reloadResources(collection, io.papermc.paper.event.server.ServerResourcesReloadedEvent.Cause.PLUGIN); // Paper - Add ServerResourcesReloadedEvent
            }
            // CraftBukkit end

        """);
    }
}
