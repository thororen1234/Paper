package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SecondaryWorldServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SecondaryWorldServer/<init>(MinecraftServer, IDataManager, int, WorldServer, MethodProfiler)", "after SecondaryWorldServer/<init>(MinecraftServer, IDataManager, int, WorldServer, MethodProfiler)/call super", """
            // CraftBukkit start - Add WorldData, Environment and ChunkGenerator arguments
            public SecondaryWorldServer(MinecraftServer minecraftserver, IDataManager idatamanager, int i, WorldServer worldserver, MethodProfiler methodprofiler, WorldData worldData, org.bukkit.World.Environment env, org.bukkit.generator.ChunkGenerator gen) {
                super(minecraftserver, idatamanager, worldData, i, methodprofiler, env, gen);
                // CraftBukkit end
        """);
        source.insert("before SecondaryWorldServer/<init>(MinecraftServer, IDataManager, int, WorldServer, MethodProfiler)/call a", """
                /* CraftBukkit start
        """);
        source.insert("tail SecondaryWorldServer/<init>(MinecraftServer, IDataManager, int, WorldServer, MethodProfiler)", """
                // CraftBukkit end */
        """);
        source.replace("tail SecondaryWorldServer/a()", "head SecondaryWorldServer/a()", """
            // protected void a() {} // CraftBukkit
        """);
        //? if < 1.9.4 {
        /*source.replace("after SecondaryWorldServer/b()/call T", "before SecondaryWorldServer/b()/s", """
                // this.scoreboard = this.a.getScoreboard(); // CraftBukkit
        """);
        *///?}
        source.replace("before SecondaryWorldServer/b()/return", "tail SecondaryWorldServer/b()", """
                return super.b(); // CraftBukkit
        """);
    }
}
