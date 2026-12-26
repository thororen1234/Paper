package io.papermc.paper.datapack;

import io.papermc.paper.event.server.ServerResourcesReloadedEvent;
import net.minecraft.server.MinecraftServer;
//? if >= 1.17.1 {
import net.minecraft.server.packs.repository.Pack;
//?} else {
/*import net.minecraft.server.packs.repository.ResourcePackLoader;
*///?}
import java.util.List;
import java.util.stream.Collectors;

public class PaperDatapack implements Datapack {
    private final String name;
    private final Compatibility compatibility;
    private final boolean enabled;

    //? if >= 1.17.1 {
    PaperDatapack(Pack loader, boolean enabled) {
        this.name = loader.getId();
        this.compatibility = Compatibility.valueOf(loader.getCompatibility().name());
    //?} else {
    /*PaperDatapack(ResourcePackLoader loader, boolean enabled) {
        this.name = loader.getName();
        this.compatibility = Compatibility.valueOf(loader.getVersion().name());
    *///?}
        this.enabled = enabled;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Compatibility getCompatibility() {
        return compatibility;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public void setEnabled(boolean enabled) {
        if (enabled == this.enabled) {
            return;
        }

        MinecraftServer server = MinecraftServer.getServer();
        //? if >= 1.17.1 {
        List<String> enabledKeys = server.getPackRepository().getSelectedPacks().stream().map(Pack::getId).collect(Collectors.toList());
        //?} else {
        /*List<String> enabledKeys = server.getResourcePackRepository().getEnabledPacks().stream().map(ResourcePackLoader::getName).collect(Collectors.toList());
        *///?}
        if (enabled) {
            enabledKeys.add(this.name);
        } else {
            enabledKeys.remove(this.name);
        }
        //? if >= 1.17.1 {
        server.reloadResources(enabledKeys, ServerResourcesReloadedEvent.Cause.PLUGIN);
        //?} else {
        /*server.reloadServerResources(enabledKeys, ServerResourcesReloadedEvent.Cause.PLUGIN);
        *///?}
    }
}
