package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SecondaryWorldServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SecondaryWorldServer/<init>(WorldServer, MinecraftServer, Executor, WorldNBTStorage, DimensionManager, GameProfilerFiller, WorldLoadListener)", "tail SecondaryWorldServer/<init>(WorldServer, MinecraftServer, Executor, WorldNBTStorage, DimensionManager, GameProfilerFiller, WorldLoadListener)", """
            // CraftBukkit start - Add WorldData, Environment and ChunkGenerator arguments
            public SecondaryWorldServer(WorldServer worldserver, MinecraftServer minecraftserver, Executor executor, WorldNBTStorage worldnbtstorage, DimensionManager dimensionmanager, GameProfilerFiller gameprofilerfiller, WorldLoadListener worldloadlistener, WorldData worldData, org.bukkit.World.Environment env, org.bukkit.generator.ChunkGenerator gen) {
                super(minecraftserver, executor, worldnbtstorage, worldData, dimensionmanager, gameprofilerfiller, worldloadlistener, env, gen);
                // worldserver.getWorldBorder().a((IWorldBorderListener) (new IWorldBorderListener.a(this.getWorldBorder())));
                // CraftBukkit end
        """);
        source.replace("before SecondaryWorldServer/a()", "tail SecondaryWorldServer", """
            // @Override // CraftBukkit
            // protected void a() {} // CraftBukkit
        """);
    }
}
