package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TagRegistry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TagRegistry/a(IReloadListener.a, IResourceManager, GameProfilerFiller, GameProfilerFiller, Executor, Executor)/pair", """
                CompletableFuture<TagRegistry.a> completablefuture4 = completablefuture.thenCombine(completablefuture1, Pair::of).thenCombine(completablefuture2.thenCombine(completablefuture3, Pair::of), (pair, pair1) -> { // CraftBukkit - decompile error
        """);
        source.insert("after TagRegistry/a(IReloadListener.a, IResourceManager, GameProfilerFiller, GameProfilerFiller, Executor, Executor)/use TagsEntity", """
                    // CraftBukkit start
                    this.blockTags.version++;
                    this.itemTags.version++;
                    this.fluidTags.version++;
                    this.entityTags.version++;
                    // CraftBukkit end
        """);
    }
}
