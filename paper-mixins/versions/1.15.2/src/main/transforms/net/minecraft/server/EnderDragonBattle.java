package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderDragonBattle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EnderDragonBattle/d", """
            public final WorldServer d; // CraftBukkit PAIL private -> public, rename world
        """);
        source.replace("after EnderDragonBattle/j", "after EnderDragonBattle/k", """
            private boolean k; private void setDragonKilled(boolean dragonKilled) { this.k = dragonKilled; } // Paper - OBFHELPER
        """);
        source.replace("after EnderDragonBattle/l", "after EnderDragonBattle/p", """
            public UUID m; // CraftBukkit PAIL private -> public, rename dragonUUID
            private boolean n; private void setScanForLegacyFight(boolean scanForLegacyFight) { this.n = scanForLegacyFight; } private boolean scanForLegacyFight() { return this.n; } // Paper - OBFHELPER
            public BlockPosition o; // CraftBukkit PAIL private -> public, rename portalLocation
            public EnumDragonRespawn p; // CraftBukkit PAIL private -> public, rename respawnPhase
        """);
        source.insert("after EnderDragonBattle/<init>(WorldServer, NBTTagCompound)/access n", """
                // Paper start
                setScanForLegacyFight(worldserver.paperConfig.scanForLegacyEnderDragon);
                if (!scanForLegacyFight()) setDragonKilled(true);
                // Paper end
        """);
        source.replace("before EnderDragonBattle/a(EnumDragonRespawn)", "head EnderDragonBattle/a(EnumDragonRespawn)", """
            public void a(EnumDragonRespawn enumdragonrespawn) { // CraftBukkit PAIL protected -> public, rename setRespawnPhase
        """);
        source.replace("before EnderDragonBattle/a(BlockPosition)/call a", "tail EnderDragonBattle/a(BlockPosition)", """
                WorldGenerator.END_GATEWAY.b(WorldGenEndGatewayConfiguration.a()).a(this.d, this.d.getChunkProvider().getChunkGenerator(), new Random(), blockposition); // CraftBukkit - decompile error
        """);
        source.replace("before EnderDragonBattle/a(boolean)/call a", "tail EnderDragonBattle/a(boolean)", """
                worldgenendtrophy.b(WorldGenFeatureConfiguration.e).a(this.d, this.d.getChunkProvider().getChunkGenerator(), new Random(), this.o); // CraftBukkit - decompile error
        """);
    }
}
