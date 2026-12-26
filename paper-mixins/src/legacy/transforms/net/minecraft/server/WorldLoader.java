package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldLoader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WorldLoader/load(WorldLoader.InitConfig, WorldLoader.WorldDataSupplier<D>, WorldLoader.ResultFactory<D, R>, Executor, Executor)/access STATIC", """
                        closeableResourceManager, layeredRegistryAccess.getLayer(RegistryLayer.STATIC), io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.INITIAL // Paper - tag lifecycle - add cause
        """);
    }
}
