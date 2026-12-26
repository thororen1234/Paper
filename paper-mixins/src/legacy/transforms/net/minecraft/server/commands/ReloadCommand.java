package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ReloadCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ReloadCommand/reloadPacks(Collection<String>, CommandSourceStack)", "after ReloadCommand/reloadPacks(Collection<String>, CommandSourceStack)/throwable", """
                source.getServer().reloadResources(dataPacks, io.papermc.paper.event.server.ServerResourcesReloadedEvent.Cause.COMMAND).exceptionally((throwable) -> { // Paper - Add ServerResourcesReloadedEvent
        """);
        source.replace(
            //? if >= 1.21.3 {
            "before ReloadCommand/reload(MinecraftServer)/use collection1", "tail ReloadCommand/reload(MinecraftServer)",
            //?} else {
            /*"after ReloadCommand/reload(MinecraftServer)/collection1", "tail ReloadCommand/reload(MinecraftServer)",
            *///?}
            """
                minecraftserver.reloadResources(collection1, io.papermc.paper.event.server.ServerResourcesReloadedEvent.Cause.PLUGIN); // Paper - Add ServerResourcesReloadedEvent
        """);
    }
}
