package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerFunctionLibrary implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "ServerFunctionLibrary/reload(PreparableReloadListener.PreparationBarrier, ResourceManager, Executor, Executor)/access tags",
            //?} else {
            /*"ServerFunctionLibrary/reload(PreparableReloadListener.PreparationBarrier, ResourceManager, ProfilerFiller, ProfilerFiller, Executor, Executor)/call getFirst",
            *///?}
            """
                            this.tags = this.tagsLoader.build((Map<ResourceLocation, List<TagLoader.EntryWithSource>>)intermediate.getFirst(), null); // Paper - command function tags are not implemented yet
        """);
    }
}
