package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SecondaryWorldServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SecondaryWorldServer/<init>(MinecraftServer, IDataManager, DimensionManager, WorldServer, MethodProfiler)", "after SecondaryWorldServer/<init>(MinecraftServer, IDataManager, DimensionManager, WorldServer, MethodProfiler)/call h", """
            // CraftBukkit start - Add WorldData, Environment and ChunkGenerator arguments
            public SecondaryWorldServer(MinecraftServer minecraftserver, IDataManager idatamanager, DimensionManager dimensionmanager, WorldServer worldserver, MethodProfiler methodprofiler, WorldData worldData, org.bukkit.World.Environment env, org.bukkit.generator.ChunkGenerator gen) {
                super(minecraftserver, idatamanager, worldserver.h(), worldData, dimensionmanager, methodprofiler, env, gen);
                // CraftBukkit end
                /* CraftBukkit start
        """);
        source.insert("tail SecondaryWorldServer/<init>(MinecraftServer, IDataManager, DimensionManager, WorldServer, MethodProfiler)", """
                // CraftBukkit end */
        """);
        source.replace("tail SecondaryWorldServer/a()", "head SecondaryWorldServer/a()", """
            // protected void a() {} // CraftBukkit
        """);
        source.replace("before SecondaryWorldServer/i_()/return", "tail SecondaryWorldServer/i_()", """
                return (SecondaryWorldServer) super.i_(); // CraftBukkit
        """);
    }
}
