package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldLoader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WorldLoader/load(WorldLoader.InitConfig, WorldLoader.WorldDataSupplier<D>, WorldLoader.ResultFactory<D, R>, Executor, Executor)/call getLayer", """
                                resources, initialLayers.getLayer(RegistryLayer.STATIC), io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.INITIAL // Paper - tag lifecycle - add cause
        """);
        source.replace("WorldLoader/load(WorldLoader.InitConfig, WorldLoader.WorldDataSupplier<D>, WorldLoader.ResultFactory<D, R>, Executor, Executor)/access WORLD_REGISTRIES", """
                            return RegistryDataLoader.load(resources, worldContextRegistries, RegistryDataLoader.WORLD_REGISTRIES, backgroundExecutor, io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.INITIAL) // Paper - tag lifecycle - add cause
        """);
        source.replace("WorldLoader/load(WorldLoader.InitConfig, WorldLoader.WorldDataSupplier<D>, WorldLoader.ResultFactory<D, R>, Executor, Executor)/access DIMENSION_REGISTRIES", """
                                                resources, dimensionContextRegistries, RegistryDataLoader.DIMENSION_REGISTRIES, backgroundExecutor, io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.INITIAL // Paper - tag lifecycle - add cause
        """);
        source.insert("after WorldLoader/load(WorldLoader.InitConfig, WorldLoader.WorldDataSupplier<D>, WorldLoader.ResultFactory<D, R>, Executor, Executor)/use mainThreadExecutor [2/3]", """
                                                            , io.papermc.paper.plugin.lifecycle.event.registrar.ReloadableRegistrarEvent.Cause.INITIAL // Paper - add registrar event cause
        """);
    }
}
