package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandReload implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """
        import io.papermc.paper.event.server.ServerResourcesReloadedEvent; // Paper
        """);
        source.replace("head CommandReload/a(Collection<String>, CommandListenerWrapper)", "after CommandReload/a(Collection<String>, CommandListenerWrapper)/call a", """
                commandlistenerwrapper.getServer().reloadServerResources(collection, ServerResourcesReloadedEvent.Cause.COMMAND).exceptionally((throwable) -> { // Paper
        """);
        source.insert("before CommandReload/a(CommandDispatcher<CommandListenerWrapper>)", """
            // CraftBukkit start
            public static void reload(MinecraftServer minecraftserver) {
                ResourcePackRepository resourcepackrepository = minecraftserver.getResourcePackRepository();
                SaveData savedata = minecraftserver.getSaveData();
                Collection<String> collection = resourcepackrepository.d();
                Collection<String> collection1 = a(resourcepackrepository, savedata, collection);
                minecraftserver.reloadServerResources(collection1, ServerResourcesReloadedEvent.Cause.PLUGIN); // Paper
            }
            // CraftBukkit end

        """);
    }
}
